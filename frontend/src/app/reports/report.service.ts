
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ActiveProductReport {
  id: number;
  name: string;
  price: number;
  stock: number;
}

export interface TopSellingProductReport {
  productId: number;
  productName: string;
  unitsSold: number;
}

export interface TopCustomerReport {
  customerId: number;
  customerName: string;
  totalOrders: number;
}

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = 'http://localhost:8080/api/reports';

  getActiveProducts(): Observable<ActiveProductReport[]> {
    return this.http.get<ActiveProductReport[]>(
      `${this.apiUrl}/active-products`
    );
  }

  getTopSellingProducts(): Observable<TopSellingProductReport[]> {
    return this.http.get<TopSellingProductReport[]>(
      `${this.apiUrl}/top-selling-products`
    );
  }

  getTopCustomers(): Observable<TopCustomerReport[]> {
    return this.http.get<TopCustomerReport[]>(
      `${this.apiUrl}/top-customers`
    );
  }
}
