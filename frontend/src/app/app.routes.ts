
import { Routes } from '@angular/router';
import { Dashboard } from './dashboard';
import { Login } from './auth/login';
import { Products } from './products/products';
import { Customers } from './customers/customers';
import { Inventory } from './inventory/inventory';
import { Orders } from './orders/orders';
import { Users } from './users/users';
import { Reports } from './reports/reports';

export const routes: Routes = [
  { path: '', component: Dashboard },
  { path: 'login', component: Login },
  { path: 'customers', component: Customers },
  { path: 'products', component: Products },
  { path: 'inventory', component: Inventory },
  { path: 'orders', component: Orders },
  { path: 'users', component: Users },
  { path: 'reports', component: Reports },
];
