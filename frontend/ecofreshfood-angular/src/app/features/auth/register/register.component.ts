import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-register',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div style="min-height: 100vh; display: flex; align-items: center; justify-content: center; padding: 40px 24px;
                background: radial-gradient(ellipse at center, rgba(22,163,74,0.06) 0%, transparent 70%);">
      <div class="card" style="width: 100%; max-width: 500px;">
        <div class="text-center mb-4">
          <div style="font-size: 3rem; margin-bottom: 12px;">🌿</div>
          <h1 style="font-size: 1.5rem; margin-bottom: 6px;">Únete a EcoFreshFood</h1>
          <p class="text-muted text-sm">Crea tu cuenta y compra productos frescos auditados</p>
        </div>

        <div class="grid-2">
          <div class="form-group">
            <label class="form-label">Nombre *</label>
            <input [(ngModel)]="form.firstName" class="form-input" placeholder="Juan" id="input-fname">
          </div>
          <div class="form-group">
            <label class="form-label">Apellido *</label>
            <input [(ngModel)]="form.lastName" class="form-input" placeholder="García" id="input-lname">
          </div>
        </div>

        <div class="form-group">
          <label class="form-label">Email *</label>
          <input [(ngModel)]="form.email" type="email" class="form-input" placeholder="juan@email.com" id="input-email">
        </div>

        <div class="form-group">
          <label class="form-label">Contraseña * (mín. 8 caracteres)</label>
          <input [(ngModel)]="form.password" type="password" class="form-input" placeholder="••••••••" id="input-password">
        </div>

        <div class="form-group">
          <label class="form-label">Teléfono</label>
          <input [(ngModel)]="form.phone" class="form-input" placeholder="+506-8888-0000" id="input-phone">
        </div>

        <div class="form-group">
          <label class="form-label">Dirección de entrega</label>
          <input [(ngModel)]="form.address" class="form-input" placeholder="Calle 1, San José" id="input-address">
        </div>

        <div *ngIf="error" class="alert alert-error">{{error}}</div>
        <div *ngIf="success" class="alert alert-success">{{success}}</div>

        <button class="btn btn-primary w-full" (click)="register()" [disabled]="loading" id="btn-register">
          <span *ngIf="loading">Registrando...</span>
          <span *ngIf="!loading">Crear Cuenta →</span>
        </button>

        <p class="text-center text-muted text-sm mt-3">
          ¿Ya tienes cuenta? <a routerLink="/login" style="color: var(--eco-accent);">Inicia sesión</a>
        </p>
      </div>
    </div>
  `
})
export class RegisterComponent {
  form = { firstName: '', lastName: '', email: '', password: '', phone: '', address: '', role: 'CUSTOMER' };
  loading = false; error = ''; success = '';

  constructor(private auth: AuthService, private router: Router) {}

  register(): void {
    this.error = ''; this.loading = true;
    this.auth.register(this.form).subscribe({
      next: () => { this.success = '¡Cuenta creada!'; setTimeout(() => this.router.navigate(['/shop']), 1500); },
      error: (e) => { this.error = e.error?.message || 'Error al registrarse. Verifica los datos.'; this.loading = false; }
    });
  }
}
