
import { Routes } from '@angular/router';
import { Dashboard } from './dashboard';
import { Login } from './auth/login';
import { Products } from './products/products';
import { Customers } from './customers/customers';
import { Inventory } from './inventory/inventory';
import { Orders } from './orders/orders';
import { Users } from './users/users';
import { Reports } from './reports/reports';
import { authGuard } from './core/auth.guard';
import { adminGuard } from './core/admin.guard';

export const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: Login },

  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'customers', component: Customers, canActivate: [authGuard] },
  { path: 'products', component: Products, canActivate: [authGuard] },
  { path: 'inventory', component: Inventory, canActivate: [authGuard] },
  { path: 'orders', component: Orders, canActivate: [authGuard] },

  { path: 'users', component: Users, canActivate: [authGuard, adminGuard] },
  { path: 'reports', component: Reports, canActivate: [authGuard, adminGuard] },

  { path: '**', redirectTo: 'login' }
];
