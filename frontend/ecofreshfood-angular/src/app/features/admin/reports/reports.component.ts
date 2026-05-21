import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../../environments/environment';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="container" style="padding: 40px 24px;">
      <div class="page-header">
        <h1 class="page-title">📊 Reportes & Analytics</h1>
        <p class="page-subtitle">Inteligencia de negocio — consumida vía Feign Client entre microservicios</p>
      </div>

      <!-- Loading -->
      <div *ngIf="loading" class="loader-container"><div class="loader"></div></div>

      <ng-container *ngIf="!loading">
        <!-- Sales KPIs -->
        <h2 style="font-size: 1.2rem; margin-bottom: 16px; color: var(--eco-text-muted); font-family: var(--font-head);">
          💰 Reporte de Ventas
        </h2>
        <div class="grid-4 mb-4" *ngIf="sales">
          <div class="stat-card">
            <div class="stat-icon">📦</div>
            <div class="stat-label">Total Pedidos</div>
            <div class="stat-value">{{sales.totalOrders}}</div>
          </div>
          <div class="stat-card" style="border-color: rgba(22,163,74,0.3);">
            <div class="stat-icon">✅</div>
            <div class="stat-label">Completados</div>
            <div class="stat-value" style="color: var(--eco-accent);">{{sales.completedOrders}}</div>
          </div>
          <div class="stat-card" style="border-color: rgba(13,148,136,0.3);">
            <div class="stat-icon">💵</div>
            <div class="stat-label">Ingresos Totales</div>
            <div class="stat-value" style="color: #5eead4;">\${{sales.totalRevenue | number:'1.2-2'}}</div>
          </div>
          <div class="stat-card">
            <div class="stat-icon">📈</div>
            <div class="stat-label">Ticket Promedio</div>
            <div class="stat-value">\${{sales.averageOrderValue | number:'1.2-2'}}</div>
          </div>
        </div>

        <!-- Orders by Status -->
        <div class="grid-2 mb-4" *ngIf="sales">
          <div class="card">
            <h3 style="margin-bottom: 16px;">📋 Pedidos por Estado</h3>
            <div *ngFor="let entry of getEntries(sales.ordersByStatus)" class="flex-between" style="padding: 10px 0; border-bottom: 1px solid var(--eco-border);">
              <span>{{entry[0]}}</span>
              <span class="badge badge-approved">{{entry[1]}}</span>
            </div>
            <div *ngIf="!sales.ordersByStatus" class="text-muted text-sm">Sin datos aún</div>
          </div>
          <div class="card">
            <h3 style="margin-bottom: 16px;">🏆 Top Clientes</h3>
            <div *ngFor="let c of sales.topCustomers; let i = index" style="padding: 10px 0; border-bottom: 1px solid var(--eco-border);">
              <span style="color: var(--eco-text-muted); margin-right: 8px;">{{i+1}}.</span>
              <span class="text-sm">{{c}}</span>
            </div>
            <div *ngIf="!sales.topCustomers?.length" class="text-muted text-sm">Sin pedidos registrados</div>
          </div>
        </div>

        <!-- Quality KPIs (Waste) -->
        <h2 style="font-size: 1.2rem; margin: 24px 0 16px; color: var(--eco-text-muted); font-family: var(--font-head);">
          🌿 Reporte de Mermas y Trazabilidad
        </h2>
        <div class="grid-4 mb-4" *ngIf="waste">
          <div class="stat-card">
            <div class="stat-icon">🔬</div>
            <div class="stat-label">Auditorías Totales</div>
            <div class="stat-value">{{waste.totalAudits}}</div>
          </div>
          <div class="stat-card" style="border-color: rgba(22,163,74,0.3);">
            <div class="stat-icon">✅</div>
            <div class="stat-label">Lotes Aprobados</div>
            <div class="stat-value" style="color: var(--eco-accent);">{{waste.approvedBatches}}</div>
          </div>
          <div class="stat-card" style="border-color: rgba(244,63,94,0.3);">
            <div class="stat-icon">❌</div>
            <div class="stat-label">Lotes Rechazados</div>
            <div class="stat-value" style="color: var(--eco-rose);">{{waste.rejectedBatches}}</div>
          </div>
          <div class="stat-card" style="border-color: rgba(13,148,136,0.3);">
            <div class="stat-icon">🎯</div>
            <div class="stat-label">Tasa Aprobación</div>
            <div class="stat-value" style="color: #5eead4; font-size: 1.5rem;">{{waste.approvalRate}}</div>
          </div>
        </div>

        <div class="card" *ngIf="waste" style="background: linear-gradient(135deg, rgba(22,163,74,0.05), rgba(13,148,136,0.05));">
          <div class="flex gap-4">
            <div>
              <div class="stat-label">Índice de Reducción de Mermas</div>
              <div style="font-size: 1.8rem; font-weight: 800; font-family: var(--font-head); margin-top: 8px;"
                   [ngStyle]="{'color': waste.wasteReductionScore === 'EXCELLENT' ? 'var(--eco-accent)' : waste.wasteReductionScore === 'GOOD' ? 'var(--eco-teal)' : 'var(--eco-amber)'}">
                {{waste.wasteReductionScore}}
              </div>
            </div>
            <div>
              <div class="stat-label">Productos Sin Stock</div>
              <div style="font-size: 1.8rem; font-weight: 800; font-family: var(--font-head); margin-top: 8px; color: var(--eco-rose);">
                {{waste.outOfStockProducts}} / {{waste.totalProducts}}
              </div>
            </div>
          </div>
        </div>

        <div *ngIf="salesError || wasteError" class="alert alert-error mt-3">
          ⚠️ Algunos servicios están temporalmente no disponibles (Circuit Breaker activo).
        </div>
      </ng-container>
    </div>
  `
})
export class ReportsComponent implements OnInit {
  sales: any = null; waste: any = null;
  loading = true; salesError = false; wasteError = false;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    Promise.all([
      this.http.get(`${environment.apiUrl}/api/reports/sales`).toPromise().then(d => this.sales = d).catch(() => this.salesError = true),
      this.http.get(`${environment.apiUrl}/api/reports/waste`).toPromise().then(d => this.waste = d).catch(() => this.wasteError = true)
    ]).finally(() => this.loading = false);
  }

  getEntries(obj: any): [string, any][] {
    return obj ? Object.entries(obj) : [];
  }
}
