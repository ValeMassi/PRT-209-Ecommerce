
import { Component, OnInit, inject, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { forkJoin } from 'rxjs';
import { finalize } from 'rxjs/operators';

import {
  ReportService,
  ActiveProductReport,
  TopSellingProductReport,
  TopCustomerReport
} from './report.service';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './reports.html',
  styleUrl: './reports.scss'
})
export class Reports implements OnInit {

  private readonly reportService = inject(ReportService);

  activeProducts = signal<ActiveProductReport[]>([]);
  topSellingProducts = signal<TopSellingProductReport[]>([]);
  topCustomers = signal<TopCustomerReport[]>([]);

  loading = signal(false);
  errorMessage = signal('');

  totalActiveProducts = computed(
    () => this.activeProducts().length
  );

  totalAvailableUnits = computed(
    () => this.activeProducts().reduce(
      (total, product) => total + product.stock,
      0
    )
  );

  totalUnitsSold = computed(
    () => this.topSellingProducts().reduce(
      (total, product) => total + product.unitsSold,
      0
    )
  );

  totalCustomers = computed(
    () => this.topCustomers().length
  );

  maxUnitsSold = computed(
    () => Math.max(
      1,
      ...this.topSellingProducts().map(product => product.unitsSold)
    )
  );

  maxCustomerOrders = computed(
    () => Math.max(
      1,
      ...this.topCustomers().map(customer => customer.totalOrders)
    )
  );

  ngOnInit(): void {
    this.loadReports();
  }

  loadReports(): void {
    this.loading.set(true);
    this.errorMessage.set('');

    forkJoin({
      activeProducts: this.reportService.getActiveProducts(),
      topSellingProducts: this.reportService.getTopSellingProducts(),
      topCustomers: this.reportService.getTopCustomers()
    })
    .pipe(
      finalize(() => this.loading.set(false))
    )
    .subscribe({
      next: response => {

        this.activeProducts.set(
          (response.activeProducts ?? []).map(product => ({
            ...product,
            price: Number(product.price || 0),
            stock: Number(product.stock || 0)
          }))
        );

        this.topSellingProducts.set(
          (response.topSellingProducts ?? []).map(product => ({
            ...product,
            unitsSold: Number(product.unitsSold || 0)
          }))
        );

        this.topCustomers.set(
          (response.topCustomers ?? []).map(customer => ({
            ...customer,
            totalOrders: Number(customer.totalOrders || 0)
          }))
        );

      },
      error: error => {
        console.error('Error loading reports:', error);

        this.errorMessage.set(
          error.error?.detail ||
          error.error?.message ||
          'No fue posible cargar los informes. Intenta nuevamente.'
        );
      }
    });
  }

  getProductBarWidth(unitsSold: number): number {
    return Math.max(
      (Number(unitsSold || 0) / this.maxUnitsSold()) * 100,
      2
    );
  }

  getCustomerBarWidth(totalOrders: number): number {
    return Math.max(
      (Number(totalOrders || 0) / this.maxCustomerOrders()) * 100,
      2
    );
  }
}
