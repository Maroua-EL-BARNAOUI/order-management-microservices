import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Api, errorText, waitForProjection } from './api';
import { Session } from './auth';
import { Order, ORDER_STATES, OrderStatus, TRANSITIONS } from './models';

@Component({ imports: [DatePipe, DecimalPipe, FormsModule, RouterLink], template: `
  <header class="page-heading"><div><h1>Commandes</h1><p>Suivez les commandes et leur statut de livraison.</p></div>
    <a class="button primary" routerLink="/commandes/nouvelle"><span aria-hidden="true">+</span> Nouvelle commande</a>
  </header>
  @if (error()) { <p class="alert" role="alert">{{ error() }}</p> }
  <section class="panel">
    <header class="panel-heading">
      <div><h2>Liste des commandes</h2><span class="muted">{{ visible.length }} commande(s)</span></div>
      <label class="search-label"><span class="sr-only">Filtrer par statut</span>
        <select aria-label="Filtrer par statut" [(ngModel)]="statusFilter"><option value="">Tous les statuts</option>
          @for (status of statuses; track status) { <option [value]="status">{{ labels[status] }}</option> }
        </select></label>
    </header>
    <div class="table-scroll"><table><thead><tr><th>Référence</th><th>Client</th><th>Date</th><th>Statut</th><th class="num">Total</th><th>Actions</th></tr></thead><tbody>
      @for (order of visible; track order.id) {
        <tr>
          <td class="mono">{{ order.id.slice(0, 8).toUpperCase() }}</td><td class="item-name">{{ names()[order.customerId] || order.customerId }}</td>
          <td>{{ order.orderDate | date:'dd MMM y, HH:mm' }}</td><td><span class="pill" [attr.data-tone]="order.status">{{ labels[order.status] }}</span></td>
          <td class="num">{{ order.total | number:'1.2-2' }}</td>
          <td><a class="button small plain" [routerLink]="['/commandes', order.id]">Détail<span class="sr-only"> {{ order.id.slice(0, 8).toUpperCase() }}</span></a></td>
        </tr>
      } @empty { <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucune commande à afficher.' }}</td></tr> }
    </tbody></table></div>
  </section>
` })
export class OrdersPage implements OnInit {
  private readonly api = inject(Api);
  readonly orders = signal<Order[]>([]);
  readonly names = signal<Record<string, string>>({});
  readonly labels = ORDER_STATES;
  readonly statuses = Object.keys(ORDER_STATES) as OrderStatus[];
  readonly loading = signal(true);
  readonly error = signal('');
  statusFilter: '' | OrderStatus = '';

  get visible() { return this.orders().filter(row => !this.statusFilter || row.status === this.statusFilter); }

  async ngOnInit() {
    try {
      const [orders, customers] = await Promise.all([this.api.orders(), this.api.customers()]);
      this.orders.set(orders);
      this.names.set(Object.fromEntries(customers.map(customer => [customer.id, customer.name])));
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.loading.set(false); }
  }
}

@Component({ imports: [DatePipe, DecimalPipe, FormsModule, RouterLink], template: `
  <a class="back-link" routerLink="/commandes">Liste des commandes</a>
  @if (error()) { <p class="alert" role="alert">{{ error() }}</p> }
  @if (notice()) { <p class="notice" role="status">{{ notice() }}</p> }
  @if (order(); as data) {
    <header class="page-heading"><div><h1>Commande {{ data.id.slice(0, 8).toUpperCase() }}</h1><p>Créée le {{ data.orderDate | date:'dd MMMM y' }} à {{ data.orderDate | date:'HH:mm' }}</p></div>
      <span class="pill hero-pill" [attr.data-tone]="data.status">{{ labels[data.status] }}</span>
    </header>
    <section class="panel summary-panel" aria-label="Informations de livraison">
      <dl><div><dt>Client</dt><dd>{{ customer() || data.customerId }}</dd></div>
        <div><dt>Adresse de livraison</dt><dd>{{ data.deliveryAddress }}</dd></div>
        <div><dt>Date de livraison</dt><dd>{{ (data.deliveryDate | date:'dd MMMM y') || 'À venir' }}</dd></div></dl>
    </section>
    <section class="panel">
      <header class="panel-heading"><h2>Lignes de commande</h2></header>
      <div class="table-scroll"><table><thead><tr><th>Produit</th><th class="num">Quantité</th><th class="num">Prix unitaire</th><th class="num">Remise</th></tr></thead><tbody>
        @for (line of data.lines; track line.id) {
          <tr><td class="item-name">{{ productNames()[line.productId] || line.productId }}</td><td class="num">{{ line.quantity }}</td>
            <td class="num">{{ line.unitPrice | number:'1.2-2' }}</td><td class="num">{{ line.discountPercent | number }} %</td></tr>
        }
      </tbody></table></div>
      <div class="total-line"><span>Total de la commande</span><strong>{{ data.total | number:'1.2-2' }}</strong></div>
    </section>
    @if (session.admin && nextStatuses().length) {
      <section class="panel form-panel"><h2>Changer le statut</h2>
        <form (ngSubmit)="changeStatus()" class="inline-form">
          <label>Nouveau statut <select aria-label="Nouveau statut" name="status" [(ngModel)]="target"><option value="">Sélectionner</option>
            @for (status of nextStatuses(); track status) { <option [value]="status">{{ labels[status] }}</option> }
          </select></label>
          <button class="button primary" [disabled]="!target || saving()">Mettre à jour</button>
        </form>
      </section>
    }
  } @else if (!error()) { <p class="muted" role="status">Chargement de la commande…</p> }
` })
export class OrderDetailsPage implements OnInit {
  readonly session = inject(Session);
  private readonly api = inject(Api);
  private readonly id = inject(ActivatedRoute).snapshot.paramMap.get('id')!;
  readonly order = signal<Order | null>(null);
  readonly productNames = signal<Record<string, string>>({});
  readonly customer = signal('');
  readonly error = signal('');
  readonly notice = signal('');
  readonly saving = signal(false);
  readonly labels = ORDER_STATES;
  readonly nextStatuses = computed(() => this.order() ? TRANSITIONS[this.order()!.status] : []);
  target: '' | OrderStatus = '';

  async ngOnInit() {
    try {
      const [order, customers, products] = await Promise.all([
        waitForProjection(() => this.api.order(this.id), () => true), this.api.customers(), this.api.products(),
      ]);
      this.order.set(order);
      this.customer.set(customers.find(customer => customer.id === order.customerId)?.name ?? '');
      this.productNames.set(Object.fromEntries(products.map(product => [product.id, product.name])));
    } catch (error) { this.error.set(errorText(error)); }
  }

  async changeStatus() {
    if (!this.target || this.saving() || !this.nextStatuses().includes(this.target)) return;
    const status = this.target;
    this.saving.set(true);
    this.error.set('');
    this.notice.set('');
    try {
      await this.api.setOrderStatus(this.id, status);
      this.order.set(await waitForProjection(() => this.api.order(this.id), row => row.status === status));
      this.target = '';
      this.notice.set('Statut mis à jour.');
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.saving.set(false); }
  }
}
