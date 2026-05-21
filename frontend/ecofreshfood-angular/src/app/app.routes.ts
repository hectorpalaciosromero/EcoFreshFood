import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', redirectTo: '/shop', pathMatch: 'full' },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'shop',
    loadComponent: () => import('./features/shop/shop.component').then(m => m.ShopComponent)
  },
  {
    path: 'quality',
    loadComponent: () => import('./features/quality/quality.component').then(m => m.QualityComponent)
  },
  {
    path: 'admin/reports',
    loadComponent: () => import('./features/admin/reports/reports.component').then(m => m.ReportsComponent)
  },
  { path: '**', redirectTo: '/shop' }
];
