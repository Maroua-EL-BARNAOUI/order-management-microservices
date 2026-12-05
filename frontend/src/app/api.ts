import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { firstValueFrom, Observable } from 'rxjs';
import { RUNTIME_CONFIG } from './auth';
import {
  Category, CategoryInput, Customer, CustomerInput, Order, OrderInput, OrderStatus, OrderWindow,
  Product, ProductInput, ProductStatus,
} from './models';

export function errorText(error: unknown) {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) return 'Le Gateway est inaccessible.';
    if (error.status === 401) return 'Votre connexion a expiré. Reconnectez-vous.';
    if (error.status === 403) return 'Votre rôle ne permet pas cette opération.';
    return error.error?.detail || error.error?.message || `La requête a échoué (HTTP ${error.status}).`;
  }
  return error instanceof Error ? error.message : 'Une erreur est survenue.';
}

@Injectable({ providedIn: 'root' })
export class Api {
  readonly base = inject(RUNTIME_CONFIG).gatewayUrl;
  private readonly http = inject(HttpClient);

  customers() { return this.get<Customer[]>('/query/customers'); }
  categories() { return this.get<Category[]>('/query/categories'); }
  products() { return this.get<Product[]>('/query/products'); }
  orders() { return this.get<Order[]>('/query/orders'); }
  order(id: string) { return this.get<Order>(`/query/orders/${id}`); }
  windows() { return this.get<OrderWindow[]>('/query/analytics/windows?limit=20'); }

  async saveCustomer(input: CustomerInput, id?: string) {
    if (!id) return (await this.create('/command/customers', input)).id;
    await this.put(`/command/customers/${id}`, input);
    return id;
  }
  createCategory(input: CategoryInput) { return this.create('/command/categories', input); }
  createProduct(input: ProductInput & Pick<Product, 'stockQuantity' | 'status'>) {
    return this.create('/command/products', input);
  }
  updateProduct(id: string, input: ProductInput) { return this.put(`/command/products/${id}`, input); }
  setProductStock(id: string, delta: number) { return this.patch(`/command/products/${id}/stock`, { delta }); }
  setProductStatus(id: string, status: ProductStatus) { return this.patch(`/command/products/${id}/status`, { status }); }
  createOrder(input: OrderInput) { return this.create('/command/orders', input); }
  setOrderStatus(id: string, status: OrderStatus) { return this.patch(`/command/orders/${id}/status`, { status }); }

  private get<T>(path: string) { return firstValueFrom(this.http.get<T>(this.base + '/api' + path)); }
  private create(path: string, input: object) {
    return firstValueFrom(this.http.post<{ id: string }>(this.base + '/api' + path, input));
  }
  private put(path: string, input: object) { return this.write(this.http.put(this.base + '/api' + path, input)); }
  private patch(path: string, input: object) { return this.write(this.http.patch(this.base + '/api' + path, input)); }
  private write(result: Observable<unknown>) { return firstValueFrom(result); }
}

export async function waitForProjection<T>(read: () => Promise<T>, match: (value: T) => boolean) {
  for (let attempt = 0; attempt < 15; attempt++) {
    try {
      const value = await read();
      if (match(value)) return value;
    } catch (error) {
      if (!(error instanceof HttpErrorResponse) || error.status !== 404) throw error;
    }
    await new Promise<void>(resolve => setTimeout(resolve, 250));
  }
  throw new Error('La commande a été enregistrée. La projection est encore en cours.');
}
