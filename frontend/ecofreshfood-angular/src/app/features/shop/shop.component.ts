import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService, Product } from '../../core/services/product.service';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-shop',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="hero">
      <div class="container">
        <div class="hero-tag">🌱 Productos frescos auditados hoy</div>
        <h1 class="hero-title">
          Frescos. Trazables.<br>
          <span class="highlight">De confianza.</span>
        </h1>
        <p class="hero-sub">Cada producto en EcoFreshFood pasa por una auditoría de calidad antes de llegar a tu mesa.</p>
        <div class="flex flex-center gap-3">
          <span class="badge badge-approved">✅ {{products.length}} productos disponibles</span>
        </div>
      </div>
    </div>

    <div class="container" style="padding-bottom: 60px;">
      <!-- Search Bar -->
      <div style="margin: 32px 0 24px; display: flex; gap: 12px; align-items: center;">
        <input
          [(ngModel)]="searchTerm"
          (ngModelChange)="filterProducts()"
          class="form-input"
          style="max-width: 400px;"
          placeholder="🔍 Buscar producto, origen, proveedor..."
        />
        <span class="text-muted text-sm">{{filtered.length}} resultados</span>
      </div>

      <!-- Loading -->
      <div *ngIf="loading" class="loader-container">
        <div class="loader"></div>
      </div>

      <!-- Error -->
      <div *ngIf="error" class="alert alert-error">{{error}}</div>

      <!-- Products Grid -->
      <div *ngIf="!loading" class="grid-4">
        <div *ngFor="let p of filtered" class="product-card">
          <div class="product-img-placeholder">{{getEmoji(p)}}</div>
          <div class="product-body">
            <div class="badge badge-approved mb-2" style="font-size:0.7rem;">
              🌿 Auditado · Origen: {{p.origin}}
            </div>
            <div class="product-name">{{p.name}}</div>
            <div class="product-origin">📍 {{p.supplierName}}</div>
            <div class="flex-between mt-3">
              <div>
                <span class="product-price">\${{p.price | number:'1.2-2'}}</span>
                <span class="product-unit"> / {{p.unit}}</span>
              </div>
              <span class="badge" [ngClass]="p.stockQuantity > 20 ? 'badge-approved' : 'badge-pending'">
                {{p.stockQuantity}} disp.
              </span>
            </div>
            <button class="btn btn-primary w-full mt-3" (click)="addToCart(p)" id="btn-add-{{p.id}}">
              Añadir al carrito
            </button>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div *ngIf="!loading && filtered.length === 0" class="empty-state">
        <div class="icon">🥬</div>
        <p>No hay productos disponibles en este momento.</p>
      </div>

      <!-- Cart Summary -->
      <div *ngIf="cart.length > 0" class="card mt-4" style="background: rgba(22,163,74,0.05);">
        <h3 style="margin-bottom: 16px;">🛒 Tu carrito ({{cart.length}} items)</h3>
        <div *ngFor="let item of cart" class="flex-between" style="padding: 8px 0; border-bottom: 1px solid var(--eco-border);">
          <span>{{item.product.name}} × {{item.qty}}</span>
          <span class="font-bold" style="color: var(--eco-accent);">\${{(item.product.price * item.qty) | number:'1.2-2'}}</span>
        </div>
        <div class="flex-between mt-3">
          <span class="font-bold">Total</span>
          <span class="product-price">\${{cartTotal | number:'1.2-2'}}</span>
        </div>
        <button class="btn btn-primary mt-3" id="btn-checkout">
          Proceder al pago →
        </button>
      </div>
    </div>
  `
})
export class ShopComponent implements OnInit {
  products: Product[] = [];
  filtered: Product[] = [];
  searchTerm = '';
  loading = true;
  error = '';
  cart: { product: Product; qty: number }[] = [];

  constructor(private productService: ProductService, public auth: AuthService) {}

  ngOnInit(): void {
    this.productService.getApproved().subscribe({
      next: data => { this.products = data; this.filtered = data; this.loading = false; },
      error: () => { this.error = 'No se pudo cargar el catálogo. Por favor intenta más tarde.'; this.loading = false; }
    });
  }

  filterProducts(): void {
    const q = this.searchTerm.toLowerCase();
    this.filtered = this.products.filter(p =>
      p.name.toLowerCase().includes(q) ||
      (p.origin || '').toLowerCase().includes(q) ||
      (p.supplierName || '').toLowerCase().includes(q)
    );
  }

  addToCart(product: Product): void {
    const existing = this.cart.find(i => i.product.id === product.id);
    existing ? existing.qty++ : this.cart.push({ product, qty: 1 });
  }

  get cartTotal(): number {
    return this.cart.reduce((sum, i) => sum + i.product.price * i.qty, 0);
  }

  getEmoji(p: Product): string {
    const name = p.name.toLowerCase();
    if (name.includes('manzana')) return '🍎';
    if (name.includes('fresa')) return '🍓';
    if (name.includes('tomate')) return '🍅';
    if (name.includes('espinaca')) return '🥬';
    if (name.includes('leche')) return '🥛';
    if (name.includes('pollo')) return '🍗';
    if (name.includes('arroz')) return '🌾';
    if (name.includes('banana')) return '🍌';
    return '🥦';
  }
}
