import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Api, errorText, waitForProjection } from './api';
import { Session } from './auth';
import { Customer, CustomerInput } from './models';

const emptyCustomer = (): CustomerInput => ({ name: '', address: '', email: '', phone: '' });

@Component({ imports: [FormsModule, RouterLink], template: `
  <header class="page-heading">
    <div><h1>Clients</h1><p>Coordonnées et adresses des clients.</p></div>
    @if (session.admin && !editor()) {
      <a class="button primary" routerLink="/clients/nouveau"><span aria-hidden="true">+</span> Ajouter un client</a>
    }
  </header>
  @if (notice()) { <p class="notice" role="status">{{ notice() }}</p> }
  @if (error()) { <p class="alert" role="alert">{{ error() }}</p> }
  @if (editor()) {
    <section class="panel form-panel">
      <h2>{{ editingId ? 'Modifier le client' : 'Nouveau client' }}</h2>
      <form (ngSubmit)="save()" #form="ngForm">
        <div class="form-grid">
          <label>Nom <input name="name" [(ngModel)]="draft.name" required maxlength="120"></label>
          <label>Adresse e-mail <input name="email" [(ngModel)]="draft.email" type="email" email required maxlength="254"></label>
          <label>Téléphone <input name="phone" [(ngModel)]="draft.phone" type="tel" maxlength="40"></label>
          <label>Adresse <input name="address" [(ngModel)]="draft.address" maxlength="255"></label>
        </div>
        <div class="form-actions">
          <button class="button primary" [disabled]="form.invalid || saving()">{{ saving() ? 'Enregistrement…' : 'Enregistrer le client' }}</button>
          @if (newRoute) { <a class="button plain" routerLink="/clients">Annuler</a> }
          @else { <button class="button plain" type="button" (click)="editor.set(false)">Annuler</button> }
        </div>
      </form>
    </section>
  }
  <section class="panel">
    <header class="panel-heading">
      <div><h2>Répertoire</h2><span class="muted">{{ customers().length }} client(s)</span></div>
      <label class="search-label"><span class="sr-only">Rechercher un client</span>
        <input type="search" placeholder="Rechercher un client" [(ngModel)]="search"></label>
    </header>
    <div class="table-scroll"><table>
      <thead><tr><th>Nom</th><th>Adresse e-mail</th><th>Téléphone</th><th>Adresse</th>@if (session.admin) { <th>Actions</th> }</tr></thead>
      <tbody>
        @for (customer of visible; track customer.id) {
          <tr><td class="item-name">{{ customer.name }}</td><td>{{ customer.email }}</td><td>{{ customer.phone || '—' }}</td><td>{{ customer.address || '—' }}</td>
            @if (session.admin) { <td><button class="button small plain" type="button" (click)="edit(customer)">Modifier</button></td> }
          </tr>
        } @empty { <tr><td colspan="5" class="empty">{{ loading() ? 'Chargement…' : 'Aucun client à afficher.' }}</td></tr> }
      </tbody>
    </table></div>
  </section>
` })
export class CustomersPage implements OnInit {
  readonly session = inject(Session);
  private readonly api = inject(Api);
  readonly newRoute = !!inject(ActivatedRoute).snapshot.data['add'];
  readonly customers = signal<Customer[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly editor = signal(this.newRoute);
  readonly notice = signal('');
  readonly error = signal('');
  draft = emptyCustomer();
  editingId?: string;
  search = '';

  get visible() {
    const query = this.search.trim().toLocaleLowerCase();
    return this.customers().filter(customer => `${customer.name} ${customer.email}`.toLocaleLowerCase().includes(query));
  }

  async ngOnInit() {
    try { this.customers.set(await this.api.customers()); }
    catch (error) { this.error.set(errorText(error)); }
    finally { this.loading.set(false); }
  }

  edit(customer: Customer) {
    this.editingId = customer.id;
    this.draft = { name: customer.name, address: customer.address, email: customer.email, phone: customer.phone };
    this.notice.set('');
    this.editor.set(true);
  }

  async save() {
    if (this.saving()) return;
    this.saving.set(true);
    this.error.set('');
    this.notice.set('');
    const input = { ...this.draft, name: this.draft.name.trim(), email: this.draft.email.trim() };
    try {
      const id = await this.api.saveCustomer(input, this.editingId);
      this.editor.set(false);
      this.customers.set(await waitForProjection(() => this.api.customers(), customers => customers.some(customer =>
        customer.id === id && customer.name === input.name && customer.email === input.email
        && customer.phone === input.phone && customer.address === input.address)));
      this.notice.set(this.editingId ? 'Client modifié.' : 'Client enregistré.');
      this.editingId = undefined;
      this.draft = emptyCustomer();
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.saving.set(false); }
  }
}
