import { DecimalPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { Api, errorText } from './api';
import { Customer, OrderLineInput, Product } from './models';

@Component({ imports: [DecimalPipe, FormsModule, RouterLink], template: `
  <a class="back-link" routerLink="/commandes">Liste des commandes</a>
  <header class="page-heading"><div><h1>Nouvelle commande</h1><p>Sélectionnez un client et les produits à livrer.</p></div></header>
  @if (error()) { <p class="alert" role="alert">{{ error() }}</p> }
  @if (!loading() && (!customers().length || !products().length)) {
    <p class="alert" role="status">La création nécessite au moins un client et un produit en stock.</p>
  }
  <form (ngSubmit)="save()" #form="ngForm">
    <section class="panel form-panel">
      <h2>Client et livraison</h2>
      <div class="form-grid">
        <label>Client <select aria-label="Client" name="customer" [(ngModel)]="customerId" (ngModelChange)="suggestAddress($event)" required>
          <option value="" disabled>Sélectionner un client</option>
          @for (customer of customers(); track customer.id) { <option [value]="customer.id">{{ customer.name }}</option> }
        </select></label>
        <label>Adresse de livraison <input name="address" [(ngModel)]="address" required maxlength="255"></label>
      </div>
    </section>
    <section class="panel form-panel">
      <div class="form-heading"><h2>Produits commandés</h2><button class="button plain" type="button" (click)="addLine()">Ajouter une ligne</button></div>
      @for (line of lines; track line; let i = $index) {
        <div class="order-form-grid">
          <label>Produit <select aria-label="Produit" [name]="'product' + i" [(ngModel)]="line.productId" required>
            <option value="" disabled>Sélectionner un produit</option>
            @for (product of products(); track product.id) { <option [value]="product.id">{{ product.name }} · {{ product.price | number:'1.2-2' }}</option> }
          </select></label>
          <label>Quantité <input [name]="'quantity' + i" [(ngModel)]="line.quantity" type="number" min="1" step="1" required></label>
          <label>Remise (%) <input [name]="'discount' + i" [(ngModel)]="line.discountPercent" type="number" min="0" max="100" step="0.01" required></label>
          <button type="button" class="button plain" [disabled]="lines.length === 1" (click)="removeLine(i)">Retirer</button>
        </div>
      }
      <div class="total-line estimate"><span>Total estimé</span><strong>{{ totalEstimate | number:'1.2-2' }}</strong></div>
    </section>
    <div class="form-actions order-actions">
      <button class="button primary" [disabled]="form.invalid || loading() || busy()">{{ busy() ? 'Création…' : 'Créer la commande' }}</button>
      <a class="button plain" routerLink="/commandes">Annuler</a>
    </div>
  </form>
` })
export class OrderFormPage implements OnInit {
  private readonly api = inject(Api);
  private readonly router = inject(Router);
  readonly customers = signal<Customer[]>([]);
  readonly products = signal<Product[]>([]);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly error = signal('');
  customerId = '';
  address = '';
  lines: OrderLineInput[] = [];

  constructor() { this.addLine(); }

  async ngOnInit() {
    try {
      const [customers, products] = await Promise.all([this.api.customers(), this.api.products()]);
      this.customers.set(customers);
      this.products.set(products.filter(product => product.status === 'AVAILABLE' && product.stockQuantity > 0));
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.loading.set(false); }
  }

  suggestAddress(id: string) { this.address = this.customers().find(customer => customer.id === id)?.address ?? ''; }
  addLine() { this.lines = [...this.lines, { productId: '', quantity: 1, discountPercent: 0 }]; }
  removeLine(index: number) { if (this.lines.length > 1) this.lines = this.lines.filter((_, i) => i !== index); }

  get totalEstimate() {
    return this.lines.reduce((total, line) => {
      const price = this.products().find(product => product.id === line.productId)?.price ?? 0;
      return total + line.quantity * price * (1 - line.discountPercent / 100);
    }, 0);
  }

  async save() {
    if (this.busy()) return;
    this.error.set('');
    if (this.lines.some(line => !Number.isInteger(line.quantity) || line.quantity < 1)) {
      this.error.set('La quantité de chaque ligne doit être un entier positif.');
      return;
    }
    this.busy.set(true);
    try {
      const { id } = await this.api.createOrder({ customerId: this.customerId, deliveryAddress: this.address.trim(), lines: this.lines });
      await this.router.navigate(['/commandes', id]);
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.busy.set(false); }
  }
}
