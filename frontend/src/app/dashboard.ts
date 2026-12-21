
import { Component, OnInit, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { AuthService } from './core/auth.service';

interface Product {
  id: number;
  active: boolean;
  stock: number;
}

interface Customer {
  id: number;
  active: boolean;
}

interface Order {
  id: number;
}

interface Movement {
  id: number;
}

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink],
  template: `
    <div class="dashboard">

      <div class="welcome">
        <div>
          <h1>Â¡Bienvenido al panel de control!</h1>
          <p>Resumen general de tu comercio electrÃ³nico.</p>
        </div>
        <span class="date-label">PRT-209 Commerce</span>
      </div>

      @if (errorMessage()) {
        <div class="error-message">{{ errorMessage() }}</div>
      }

      <div class="stats-grid">

        <div class="stat-card">
          <div class="stat-header">
            <span>Productos activos</span>
            <span class="stat-icon blue">â–£</span>
          </div>
          <h2>{{ totalActiveProducts() }}</h2>
          <p>Productos disponibles</p>
        </div>

        <div class="stat-card">
          <div class="stat-header">
            <span>Ã“rdenes registradas</span>
            <span class="stat-icon purple">â–§</span>
          </div>
          <h2>{{ totalOrders() }}</h2>
          <p>Ã“rdenes del sistema</p>
        </div>

        <div class="stat-card">
          <div class="stat-header">
            <span>Clientes</span>
            <span class="stat-icon orange">â™™</span>
          </div>
          <h2>{{ totalActiveCustomers() }}</h2>
          <p>Clientes registrados</p>
        </div>

        <div class="stat-card">
          <div class="stat-header">
            <span>Movimientos de inventario</span>
            <span class="stat-icon green">â–¤</span>
          </div>
          <h2>{{ totalMovements() }}</h2>
          <p>Movimientos registrados</p>
        </div>

      </div>

      <div class="dashboard-grid">

        <section class="dashboard-card">
          <div class="card-heading">
            <h3>Resumen del sistema</h3>
            <span class="available">Sistema activo</span>
          </div>

          <div class="summary-item">
            <span>GestiÃ³n de productos</span>
            <strong>Disponible</strong>
          </div>
          <div class="summary-item">
            <span>Control de inventario</span>
            <strong>Disponible</strong>
          </div>
          <div class="summary-item">
            <span>GestiÃ³n de Ã³rdenes</span>
            <strong>Disponible</strong>
          </div>
          <div class="summary-item">
            <span>GestiÃ³n de clientes</span>
            <strong>Disponible</strong>
          </div>

          @if (isAdmin()) {
            <div class="summary-item">
              <span>AdministraciÃ³n de usuarios</span>
              <strong>Disponible</strong>
            </div>
            <div class="summary-item">
              <span>Informes y estadÃ­sticas</span>
              <strong>Disponible</strong>
            </div>
          }
        </section>

        <section class="dashboard-card">
          <div class="card-heading">
            <h3>Accesos rÃ¡pidos</h3>
          </div>

          <div class="quick-actions">
            <a routerLink="/products">+ Gestionar productos</a>
            <a routerLink="/inventory">+ Consultar inventario</a>
            <a routerLink="/customers">+ Consultar clientes</a>
            <a routerLink="/orders">+ Consultar Ã³rdenes</a>

            @if (isAdmin()) {
              <a routerLink="/reports">+ Ver informes</a>
            }
          </div>
        </section>

      </div>

      <div class="dashboard-footer">
        <span>InformaciÃ³n del comercio</span>
        <button type="button" class="refresh-button"
          (click)="loadDashboard()">
          â†» Actualizar informaciÃ³n
        </button>
      </div>

    </div>
  `,
  styles: [`
    .dashboard { display:flex; flex-direction:column; gap:25px; }
    .welcome { display:flex; justify-content:space-between; align-items:center; }
    .welcome h1 { font-size:23px; margin:0 0 8px; color:#263247; }
    .welcome p { color:#8994a5; margin:0; font-size:14px; }
    .date-label { color:#3478f6; background:#eaf1ff; padding:9px 14px; border-radius:8px; font-size:12px; font-weight:600; }
    .stats-grid { display:grid; grid-template-columns:repeat(4,1fr); gap:18px; }
    .stat-card,.dashboard-card { background:white; border:1px solid #e9edf3; border-radius:12px; padding:22px; }
    .stat-header { display:flex; justify-content:space-between; align-items:center; color:#7b8799; font-size:13px; gap:10px; }
    .stat-icon { width:36px; height:36px; border-radius:9px; display:grid; place-items:center; font-size:19px; }
    .blue { background:#eaf1ff; color:#3478f6; }
    .purple { background:#f0eaff; color:#8256d0; }
    .orange { background:#fff1e5; color:#ed963c; }
    .green { background:#e4f8ef; color:#27a879; }
    .stat-card h2 { font-size:28px; margin:18px 0 5px; color:#263247; }
    .stat-card p { color:#9aa4b2; font-size:12px; margin:0; }
    .dashboard-grid { display:grid; grid-template-columns:1fr 1fr; gap:20px; }
    .card-heading { display:flex; justify-content:space-between; align-items:center; margin-bottom:20px; }
    .card-heading h3 { margin:0; font-size:16px; color:#263247; }
    .available { color:#209b70; background:#e6f8f0; padding:6px 9px; border-radius:6px; font-size:11px; }
    .summary-item { display:flex; justify-content:space-between; padding:15px 0; border-bottom:1px solid #edf0f5; font-size:13px; color:#697589; gap:10px; }
    .summary-item strong { color:#209b70; font-size:12px; }
    .quick-actions { display:grid; gap:12px; }
    .quick-actions a { text-decoration:none; color:#3478f6; background:#f5f8ff; padding:13px; border-radius:8px; font-size:13px; transition:0.2s; }
    .quick-actions a:hover { background:#eaf1ff; }
    .dashboard-footer { display:flex; justify-content:space-between; align-items:center; gap:15px; color:#8994a5; font-size:12px; }
    .refresh-button { border:0; border-radius:8px; padding:11px 15px; background:#3478f6; color:white; font-weight:600; cursor:pointer; }
    .error-message { padding:12px 15px; background:#fff0f0; color:#c0392b; border-radius:8px; font-size:13px; }
    @media(max-width:1050px) { .stats-grid { grid-template-columns:repeat(2,1fr); } }
    @media(max-width:650px) {
      .stats-grid,.dashboard-grid { grid-template-columns:1fr; }
      .welcome,.dashboard-footer { align-items:flex-start; gap:12px; flex-direction:column; }
    }
  `]
})
export class Dashboard implements OnInit {

  private readonly http = inject(HttpClient);
  private readonly authService = inject(AuthService);
  private readonly apiUrl = '/api';

  readonly isAdmin = signal(this.authService.isAdmin());

  totalActiveProducts = signal(0);
  totalOrders = signal(0);
  totalActiveCustomers = signal(0);
  totalMovements = signal(0);
  errorMessage = signal('');

  ngOnInit(): void {
    this.loadDashboard();
  }

  loadDashboard(): void {
    this.errorMessage.set('');

    this.http.get<Product[]>(`${this.apiUrl}/products`).subscribe({
      next: data => {
        this.totalActiveProducts.set(
          data.filter(product => product.active === true).length
        );
      },
      error: error => {
        console.error('Products error:', error);
        this.errorMessage.set('Error consultando productos.');
      }
    });

    this.http.get<Order[]>(`${this.apiUrl}/orders`).subscribe({
      next: data => this.totalOrders.set(data.length),
      error: error => {
        console.error('Orders error:', error);
        this.errorMessage.set('Error consultando Ã³rdenes.');
      }
    });

    this.http.get<Customer[]>(`${this.apiUrl}/customers`).subscribe({
      next: data => {
        this.totalActiveCustomers.set(
          data.filter(customer => customer.active === true).length
        );
      },
      error: error => {
        console.error('Customers error:', error);
        this.errorMessage.set('Error consultando clientes.');
      }
    });

    this.http.get<Movement[]>(`${this.apiUrl}/inventory/movements`).subscribe({
      next: data => this.totalMovements.set(data.length),
      error: error => {
        console.error('Movements error:', error);
        this.errorMessage.set('Error consultando movimientos.');
      }
    });
  }
}
