
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Product } from '../products/product.service';

export type InventoryMovementType = 'ENTRY' | 'EXIT' | 'ADJUSTMENT';

export interface InventoryMovementRequest {
  productId: number;
  movementType: InventoryMovementType;
  quantity: number;
  reason: string;
}

export interface InventoryMovement {
  id: number;
  product: Product;
  movementType: InventoryMovementType;
  quantity: number;
  previousStock: number;
  newStock: number;
  reason: string | null;
  createdAt: string;
}

@Injectable({
  providedIn: 'root'
})
export class InventoryService {

  private readonly http = inject(HttpClient);

  private readonly inventoryUrl = 'http://localhost:8080/api/inventory';
  private readonly productsUrl = 'http://localhost:8080/api/products';

  getProducts(): Observable<Product[]> {
    return this.http.get<Product[]>(this.productsUrl);
  }

  getMovements(): Observable<InventoryMovement[]> {
    return this.http.get<InventoryMovement[]>(
      `${this.inventoryUrl}/movements`
    );
  }

  registerMovement(
    request: InventoryMovementRequest
  ): Observable<InventoryMovement> {
    return this.http.post<InventoryMovement>(
      `${this.inventoryUrl}/movements`,
      request
    );
  }
}
