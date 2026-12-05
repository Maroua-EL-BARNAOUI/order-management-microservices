import { Routes } from '@angular/router';
import { accessGuard } from './auth';
import { AccessDenied, HomePage } from './shell';

export const routes: Routes = [
  { path: '', pathMatch: 'full', component: HomePage },
  { path: 'acces-refuse', component: AccessDenied },
  { path: 'clients', canActivate: [accessGuard], loadComponent: () => import('./customers').then(m => m.CustomersPage) },
  { path: 'clients/nouveau', canActivate: [accessGuard], data: { admin: true, add: true },
    loadComponent: () => import('./customers').then(m => m.CustomersPage) },
  { path: 'catalogue', canActivate: [accessGuard], loadComponent: () => import('./catalog').then(m => m.CatalogPage) },
  { path: 'catalogue/ajouter', canActivate: [accessGuard], data: { admin: true, add: true },
    loadComponent: () => import('./catalog').then(m => m.CatalogPage) },
  { path: 'commandes', canActivate: [accessGuard], loadComponent: () => import('./orders').then(m => m.OrdersPage) },
  { path: 'commandes/nouvelle', canActivate: [accessGuard], loadComponent: () => import('./order-form').then(m => m.OrderFormPage) },
  { path: 'commandes/:id', canActivate: [accessGuard], loadComponent: () => import('./orders').then(m => m.OrderDetailsPage) },
  { path: 'analytics', canActivate: [accessGuard], loadComponent: () => import('./analytics').then(m => m.AnalyticsPage) },
  { path: '**', redirectTo: '' },
];
