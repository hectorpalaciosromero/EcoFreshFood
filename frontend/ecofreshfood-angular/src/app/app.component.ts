import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from './core/services/auth.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, RouterLinkActive],
  template: `
    <nav class="navbar">
      <a routerLink="/shop" class="navbar-brand">
        <span class="leaf">🌿</span>
        EcoFreshFood
      </a>
      <div class="navbar-links">
        <a routerLink="/shop" routerLinkActive="active" class="nav-link">🛒 Tienda</a>
        <ng-container *ngIf="auth.hasRole('INSPECTOR', 'ADMIN')">
          <a routerLink="/quality" routerLinkActive="active" class="nav-link">🔬 Calidad</a>
        </ng-container>
        <ng-container *ngIf="auth.hasRole('ADMIN')">
          <a routerLink="/admin/reports" routerLinkActive="active" class="nav-link">📊 Reportes</a>
        </ng-container>
        <ng-container *ngIf="auth.isAuthenticated(); else guestLinks">
          <span style="padding: 8px 12px; font-size:0.8rem; color: var(--eco-text-muted);">
            {{auth.currentUser?.firstName}} · {{auth.currentUser?.role}}
          </span>
          <button class="btn btn-outline btn-sm" (click)="auth.logout()">Salir</button>
        </ng-container>
        <ng-template #guestLinks>
          <a routerLink="/login"    class="btn btn-outline btn-sm">Ingresar</a>
          <a routerLink="/register" class="btn btn-primary btn-sm">Registrarse</a>
        </ng-template>
      </div>
    </nav>
    <router-outlet></router-outlet>
  `
})
export class AppComponent {
  constructor(public auth: AuthService) {}
}
