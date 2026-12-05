import { DecimalPipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Api, errorText, waitForProjection } from './api';
import { Session } from './auth';
import { Category, CategoryInput, Product, PRODUCT_STATES, ProductInput, ProductStatus } from './models';

interface ProductDraft extends ProductInput { stockQuantity: number; status: ProductStatus; }
const emptyProduct = (): ProductDraft => ({ name: '', categoryId: '', price: 0, stockQuantity: 0, status: 'OUT_OF_STOCK' });

@Component({ imports: [DecimalPipe, FormsModule, RouterLink], template: `
  <header class="page-heading">
    <div><h1>Catalogue</h1><p>Catégories, prix et disponibilité des produits.</p></div>
    @if (session.admin && !editor()) { <a class="button primary" routerLink="/catalogue/ajouter"><span aria-hidden="true">+</span> Ajouter au catalogue</a> }
  </header>
  @if (notice()) { <p class="notice" role="status">{{ notice() }}</p> }
  @if (error()) { <p class="alert" role="alert">{{ error() }}</p> }
  @if (editor()) {
    <section class="panel form-panel">
      <div class="form-heading"><h2>{{ editing ? 'Modifier le produit' : 'Ajouter au catalogue' }}</h2>
        @if (!editing) {
          <div class="segments" aria-label="Type de saisie">
            <button class="button plain" type="button" [attr.aria-pressed]="editor() === 'product'" (click)="editor.set('product')">Produit</button>
            <button class="button plain" type="button" [attr.aria-pressed]="editor() === 'category'" (click)="editor.set('category')">Catégorie</button>
          </div>
        }
      </div>
      @if (editor() === 'category') {
        <form (ngSubmit)="saveCategory()" #categoryForm="ngForm">
          <div class="form-grid">
            <label>Nom de la catégorie <input name="categoryName" [(ngModel)]="categoryDraft.name" required maxlength="120"></label>
            <label>Description <input name="categoryDescription" [(ngModel)]="categoryDraft.description" maxlength="255"></label>
          </div>
          <div class="form-actions"><button class="button primary" [disabled]="categoryForm.invalid || busy()">Enregistrer la catégorie</button><a class="button plain" routerLink="/catalogue">Annuler</a></div>
        </form>
      } @else {
        <form (ngSubmit)="saveProduct()" #productForm="ngForm">
          <div class="form-grid">
            <label>Nom du produit <input name="productName" [(ngModel)]="productDraft.name" required maxlength="120"></label>
            <label>Catégorie <select aria-label="Catégorie" name="category" [(ngModel)]="productDraft.categoryId" required>
              <option value="" disabled>Sélectionner une catégorie</option>
              @for (category of categories(); track category.id) { <option [value]="category.id">{{ category.name }}</option> }
            </select></label>
            <label>Prix unitaire <input name="price" [(ngModel)]="productDraft.price" type="number" min="0.01" step="0.01" required></label>
            <label>Quantité en stock <input name="stock" [(ngModel)]="productDraft.stockQuantity" type="number" min="0" step="1" required></label>
            <label>État du produit <select aria-label="État du produit" name="status" [(ngModel)]="productDraft.status" required>
              @for (status of states; track status) { <option [value]="status">{{ labels[status] }}</option> }
            </select></label>
          </div>
          <div class="form-actions">
            <button class="button primary" [disabled]="productForm.invalid || busy()">{{ busy() ? 'Enregistrement…' : 'Enregistrer le produit' }}</button>
            @if (newRoute) { <a class="button plain" routerLink="/catalogue">Annuler</a> }
            @else { <button class="button plain" type="button" (click)="editor.set(null)">Annuler</button> }
          </div>
        </form>
      }
    </section>
  }
  <section class="panel">
    <header class="panel-heading">
      <div><h2>Produits</h2><span class="muted">{{ visible.length }} produit(s)</span></div>
      <label class="search-label"><span class="sr-only">Filtrer par catégorie</span>
        <select aria-label="Filtrer par catégorie" [(ngModel)]="categoryFilter"><option value="">Toutes les catégories</option>
          @for (category of categories(); track category.id) { <option [value]="category.id">{{ category.name }}</option> }
        </select></label>
    </header>
    <div class="table-scroll"><table>
      <thead><tr><th>Produit</th><th>Catégorie</th><th class="num">Prix unitaire</th><th class="num">En stock</th><th>État</th>@if (session.admin) { <th>Actions</th> }</tr></thead>
      <tbody>
        @for (product of visible; track product.id) {
          <tr><td class="item-name">{{ product.name }}</td><td>{{ categoryName(product.categoryId) }}</td>
            <td class="num">{{ product.price | number:'1.2-2' }}</td><td class="num">{{ product.stockQuantity }}</td>
            <td><span class="pill" [attr.data-tone]="product.status">{{ labels[product.status] }}</span></td>
            @if (session.admin) { <td><button class="button small plain" type="button" (click)="edit(product)">Modifier</button></td> }
          </tr>
        } @empty { <tr><td colspan="6" class="empty">{{ loading() ? 'Chargement…' : 'Aucun produit à afficher.' }}</td></tr> }
      </tbody>
    </table></div>
  </section>
  <section class="panel">
    <header class="panel-heading"><div><h2>Catégories</h2><span class="muted">{{ categories().length }} catégorie(s)</span></div></header>
    <div class="table-scroll"><table><thead><tr><th>Nom</th><th>Description</th></tr></thead><tbody>
      @for (category of categories(); track category.id) { <tr><td class="item-name">{{ category.name }}</td><td>{{ category.description || '—' }}</td></tr> }
      @empty { <tr><td colspan="2" class="empty">{{ loading() ? 'Chargement…' : 'Aucune catégorie à afficher.' }}</td></tr> }
    </tbody></table></div>
  </section>
` })
export class CatalogPage implements OnInit {
  readonly session = inject(Session);
  private readonly api = inject(Api);
  readonly newRoute = !!inject(ActivatedRoute).snapshot.data['add'];
  readonly editor = signal<'product' | 'category' | null>(this.newRoute ? 'product' : null);
  readonly categories = signal<Category[]>([]);
  readonly products = signal<Product[]>([]);
  readonly loading = signal(true);
  readonly busy = signal(false);
  readonly notice = signal('');
  readonly error = signal('');
  readonly labels = PRODUCT_STATES;
  readonly states = Object.keys(PRODUCT_STATES) as ProductStatus[];
  categoryDraft: CategoryInput = { name: '', description: '' };
  productDraft = emptyProduct();
  categoryFilter = '';
  editing?: Product;

  get visible() { return this.products().filter(product => !this.categoryFilter || product.categoryId === this.categoryFilter); }
  categoryName(id: string) { return this.categories().find(category => category.id === id)?.name ?? '—'; }

  async ngOnInit() {
    try {
      const [categories, products] = await Promise.all([this.api.categories(), this.api.products()]);
      this.categories.set(categories);
      this.products.set(products);
    } catch (error) { this.error.set(errorText(error)); }
    finally { this.loading.set(false); }
  }

  edit(product: Product) {
    this.editing = product;
    this.productDraft = { ...product };
    this.notice.set('');
    this.editor.set('product');
  }

  async saveCategory() {
    await this.save(async () => {
      const { id } = await this.api.createCategory(this.categoryDraft);
      this.editor.set(null);
      this.categories.set(await waitForProjection(() => this.api.categories(), rows => rows.some(row => row.id === id)));
      this.categoryDraft = { name: '', description: '' };
      this.notice.set('Catégorie enregistrée.');
    });
  }

  async saveProduct() {
    await this.save(async () => {
      const { name, categoryId, price, stockQuantity, status } = this.productDraft;
      if (!Number.isInteger(stockQuantity)) throw new Error('La quantité en stock doit être un entier.');
      const input = { name, categoryId, price };
      const expectedStatus = status === 'AVAILABLE' && stockQuantity === 0 ? 'OUT_OF_STOCK'
        : status === 'OUT_OF_STOCK' && stockQuantity > 0 ? 'AVAILABLE' : status;
      let id: string;
      if (this.editing) {
        const previous = this.editing;
        id = previous.id;
        await this.api.updateProduct(id, input);
        let currentStatus = previous.status;
        if (stockQuantity !== previous.stockQuantity) {
          await this.api.setProductStock(id, stockQuantity - previous.stockQuantity);
          if (stockQuantity === 0) currentStatus = 'OUT_OF_STOCK';
          else if (currentStatus === 'OUT_OF_STOCK') currentStatus = 'AVAILABLE';
        }
        if (expectedStatus !== currentStatus) await this.api.setProductStatus(id, expectedStatus);
      } else {
        id = (await this.api.createProduct({ ...input, stockQuantity, status: expectedStatus })).id;
      }
      this.editor.set(null);
      this.products.set(await waitForProjection(() => this.api.products(), rows => rows.some(row =>
        row.id === id && row.name === name && row.categoryId === categoryId && row.price === price
        && row.stockQuantity === stockQuantity && row.status === expectedStatus)));
      this.notice.set(this.editing ? 'Produit modifié.' : 'Produit enregistré.');
      this.editing = undefined;
      this.productDraft = emptyProduct();
    });
  }

  private async save(task: () => Promise<void>) {
    if (this.busy()) return;
    this.busy.set(true);
    this.error.set('');
    this.notice.set('');
    try { await task(); }
    catch (error) { this.error.set(errorText(error)); }
    finally { this.busy.set(false); }
  }
}
