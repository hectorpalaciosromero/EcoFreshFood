import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  template: `
    <div style="min-height: 100vh; display: flex; align-items: center; justify-content: center;
                background: radial-gradient(ellipse at center, rgba(22,163,74,0.06) 0%, transparent 70%);">
      <div class="card" style="width: 100%; max-width: 420px;">
        <div class="text-center mb-4">
          <div style="font-size: 3rem; margin-bottom: 12px;">🌿</div>
          <h1 style="font-size: 1.5rem; margin-bottom: 6px;">Bienvenido de vuelta</h1>
          <p class="text-muted text-sm">Ingresa a tu cuenta EcoFreshFood</p>
        </div>

        <div class="form-group">
          <label class="form-label">Email</label>
          <input [(ngModel)]="email" type="email" class="form-input" placeholder="tu@email.com" id="input-email">
        </div>
        <div class="form-group">
          <label class="form-label">Contraseña</label>
          <input [(ngModel)]="password" type="password" class="form-input" placeholder="••••••••" id="input-password">
        </div>

        <div *ngIf="error" class="alert alert-error">{{error}}</div>

        <button class="btn btn-primary w-full" (click)="login()" [disabled]="loading" id="btn-login">
          <span *ngIf="loading">Ingresando...</span>
          <span *ngIf="!loading">Ingresar →</span>
        </button>

        <p class="text-center text-muted text-sm mt-3">
          ¿No tienes cuenta? <a routerLink="/register" style="color: var(--eco-accent);">Regístrate aquí</a>
        </p>

        <div class="card mt-3" style="font-size: 0.78rem; padding: 12px 16px; background: rgba(22,163,74,0.05);">
          <p class="text-muted" style="margin-bottom: 6px; font-weight: 600;">Credenciales de prueba:</p>
          <p class="text-muted">Admin: admin&#64;ecofreshfood.com</p>
          <p class="text-muted">Inspector: inspector&#64;ecofreshfood.com</p>
        </div>
      </div>
    </div>
  `
})
export class LoginComponent {
  email = ''; password = ''; loading = false; error = '';

  constructor(private auth: AuthService, private router: Router) {}

  login(): void {
    this.error = ''; this.loading = true;
    this.auth.login(this.email, this.password).subscribe({
      next: () => this.router.navigate(['/shop']),
      error: (e) => { this.error = 'Credenciales incorrectas. Inténtalo nuevamente.'; this.loading = false; }
    });
  }
}
