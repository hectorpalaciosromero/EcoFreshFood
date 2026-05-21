import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

interface QualityAudit {
  id: number;
  batchCode: string;
  productName: string;
  supplierName: string;
  origin: string;
  harvestDate: string;
  receptionDate: string;
  temperatureOnArrival: number;
  freshnessGrade: string;
  quantityReceived: number;
  quantityApproved: number;
  quantityRejected: number;
  observations: string;
  result: 'PENDING' | 'APPROVED' | 'REJECTED' | 'PARTIAL';
  inspectorEmail: string;
  createdAt: string;
}

@Component({
  selector: 'app-quality',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container" style="padding: 40px 24px;">
      <div class="page-header flex-between">
        <div>
          <h1 class="page-title">🔬 Control de Calidad</h1>
          <p class="page-subtitle">Trazabilidad y auditorías de lotes de productos frescos</p>
        </div>
        <button class="btn btn-primary" (click)="showForm = !showForm" id="btn-new-audit">
          {{showForm ? '✕ Cancelar' : '+ Nueva Auditoría'}}
        </button>
      </div>

      <!-- Stats Row -->
      <div class="grid-4 mb-4" *ngIf="stats">
        <div class="stat-card">
          <div class="stat-icon">📦</div>
          <div class="stat-label">Total Auditorías</div>
          <div class="stat-value">{{stats.totalAudits}}</div>
        </div>
        <div class="stat-card" style="border-color: rgba(22,163,74,0.3);">
          <div class="stat-icon">✅</div>
          <div class="stat-label">Aprobados</div>
          <div class="stat-value" style="color: var(--eco-accent);">{{stats.approved}}</div>
        </div>
        <div class="stat-card" style="border-color: rgba(244,63,94,0.3);">
          <div class="stat-icon">❌</div>
          <div class="stat-label">Rechazados</div>
          <div class="stat-value" style="color: var(--eco-rose);">{{stats.rejected}}</div>
        </div>
        <div class="stat-card" style="border-color: rgba(245,158,11,0.3);">
          <div class="stat-icon">⏳</div>
          <div class="stat-label">Pendientes</div>
          <div class="stat-value" style="color: var(--eco-amber);">{{stats.pending}}</div>
        </div>
      </div>

      <!-- New Audit Form -->
      <div *ngIf="showForm" class="card mb-4">
        <h3 style="margin-bottom: 20px;">📝 Registrar Auditoría de Lote</h3>
        <div class="grid-2">
          <div class="form-group">
            <label class="form-label">Código de Lote *</label>
            <input [(ngModel)]="form.batchCode" class="form-input" placeholder="e.g., BATCH-2024-023" id="input-batch">
          </div>
          <div class="form-group">
            <label class="form-label">ID Producto *</label>
            <input [(ngModel)]="form.productId" type="number" class="form-input" placeholder="1" id="input-pid">
          </div>
          <div class="form-group">
            <label class="form-label">Nombre del Producto *</label>
            <input [(ngModel)]="form.productName" class="form-input" placeholder="Manzanas Fuji" id="input-pname">
          </div>
          <div class="form-group">
            <label class="form-label">Proveedor *</label>
            <input [(ngModel)]="form.supplierName" class="form-input" placeholder="Granja Los Pinos" id="input-supplier">
          </div>
          <div class="form-group">
            <label class="form-label">Origen</label>
            <input [(ngModel)]="form.origin" class="form-input" placeholder="Valle Central, CR" id="input-origin">
          </div>
          <div class="form-group">
            <label class="form-label">Temperatura al llegar (°C) *</label>
            <input [(ngModel)]="form.temperatureOnArrival" type="number" class="form-input" placeholder="4.5" id="input-temp">
          </div>
          <div class="form-group">
            <label class="form-label">Grado de Frescura</label>
            <select [(ngModel)]="form.freshnessGrade" class="form-input" id="select-grade">
              <option value="A">A — Excelente</option>
              <option value="B">B — Bueno</option>
              <option value="C">C — Regular</option>
              <option value="D">D — Deficiente</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Cantidad Recibida *</label>
            <input [(ngModel)]="form.quantityReceived" type="number" class="form-input" placeholder="200" id="input-qty">
          </div>
        </div>
        <div class="form-group">
          <label class="form-label">Observaciones</label>
          <textarea [(ngModel)]="form.observations" class="form-input" rows="3" placeholder="Notas del inspector..." id="input-obs"></textarea>
        </div>
        <button class="btn btn-primary" (click)="submitAudit()" id="btn-submit-audit">
          Registrar Auditoría →
        </button>
        <div *ngIf="formError" class="alert alert-error mt-2">{{formError}}</div>
        <div *ngIf="formSuccess" class="alert alert-success mt-2">{{formSuccess}}</div>
      </div>

      <!-- Audits Table -->
      <div class="table-container">
        <div *ngIf="loading" class="loader-container"><div class="loader"></div></div>
        <table *ngIf="!loading">
          <thead>
            <tr>
              <th>Lote</th><th>Producto</th><th>Proveedor</th>
              <th>Temp.</th><th>Grado</th><th>Cant.</th><th>Resultado</th><th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let a of audits">
              <td><span class="font-bold">{{a.batchCode}}</span></td>
              <td>{{a.productName}}</td>
              <td class="text-muted">{{a.supplierName}}</td>
              <td>{{a.temperatureOnArrival}}°C</td>
              <td><span class="badge" [ngClass]="gradeClass(a.freshnessGrade)">{{a.freshnessGrade}}</span></td>
              <td>{{a.quantityReceived}}</td>
              <td>
                <span class="badge" [ngClass]="resultClass(a.result)">
                  {{resultLabel(a.result)}}
                </span>
              </td>
              <td>
                <div *ngIf="a.result === 'PENDING'" class="flex gap-2">
                  <button class="btn btn-outline btn-sm" (click)="approve(a.id)" [id]="'btn-approve-'+a.id">✅ Aprobar</button>
                  <button class="btn btn-danger btn-sm" (click)="reject(a.id)" [id]="'btn-reject-'+a.id">❌ Rechazar</button>
                </div>
                <span *ngIf="a.result !== 'PENDING'" class="text-muted text-sm">Revisado</span>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  `
})
export class QualityComponent implements OnInit {
  audits: QualityAudit[] = [];
  stats: any = null;
  loading = true;
  showForm = false;
  formError = ''; formSuccess = '';

  form: any = {
    batchCode: '', productId: null, productName: '', supplierName: '',
    origin: '', temperatureOnArrival: null, freshnessGrade: 'A',
    quantityReceived: null, quantityApproved: 0, quantityRejected: 0,
    observations: '', inspectorId: 2, inspectorEmail: 'inspector@ecofreshfood.com',
    harvestDate: new Date().toISOString().split('T')[0],
    receptionDate: new Date().toISOString().split('T')[0]
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.loadAudits(); this.loadStats();
  }

  loadAudits(): void {
    this.loading = true;
    this.http.get<QualityAudit[]>(`${environment.apiUrl}/api/quality`).subscribe({
      next: data => { this.audits = data; this.loading = false; },
      error: () => this.loading = false
    });
  }

  loadStats(): void {
    this.http.get<any>(`${environment.apiUrl}/api/quality/stats`)
      .subscribe(data => this.stats = data);
  }

  submitAudit(): void {
    this.formError = ''; this.formSuccess = '';
    this.http.post<QualityAudit>(`${environment.apiUrl}/api/quality`, this.form).subscribe({
      next: () => {
        this.formSuccess = '¡Auditoría registrada exitosamente!';
        this.loadAudits(); this.loadStats(); this.showForm = false;
      },
      error: () => this.formError = 'Error al registrar la auditoría. Verifique los datos.'
    });
  }

  approve(id: number): void {
    this.http.patch(`${environment.apiUrl}/api/quality/${id}/approve`, {}).subscribe(() => {
      this.loadAudits(); this.loadStats();
    });
  }

  reject(id: number): void {
    const reason = prompt('Motivo de rechazo:') || 'No cumple estándares de calidad';
    this.http.patch(`${environment.apiUrl}/api/quality/${id}/reject?reason=${encodeURIComponent(reason)}`, {})
      .subscribe(() => { this.loadAudits(); this.loadStats(); });
  }

  resultClass(r: string): string {
    return r === 'APPROVED' ? 'badge-approved' : r === 'REJECTED' ? 'badge-rejected' : 'badge-pending';
  }
  resultLabel(r: string): string {
    return { APPROVED: '✅ Aprobado', REJECTED: '❌ Rechazado', PENDING: '⏳ Pendiente', PARTIAL: '⚠️ Parcial' }[r] || r;
  }
  gradeClass(g: string): string {
    return g === 'A' ? 'badge-approved' : g === 'B' ? 'badge-pending' : 'badge-rejected';
  }
}
