
import {
  Component,
  inject,
  signal,
  computed,
  OnInit
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import {
  InventoryService,
  InventoryMovement,
  InventoryMovementRequest,
  InventoryMovementType
} from './inventory.service';

import { Product } from '../products/product.service';

@Component({
  selector: 'app-inventory',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './inventory.html',
  styleUrl: './inventory.scss'
})
export class Inventory implements OnInit {

  private readonly inventoryService = inject(InventoryService);

  products = signal<Product[]>([]);
  movements = signal<InventoryMovement[]>([]);

  loading = signal(false);
  saving = signal(false);

  error = signal('');
  message = signal('');

  showForm = signal(false);

  totalProducts = computed(() => this.products().length);

  get totalUnits(): number {
    return this.products().reduce(
      (total, product) => total + Number(product.stock || 0),
      0
    );
  }

  lowStockProducts = computed(() =>
    this.products().filter(
      product => product.stock > 0 && product.stock <= 5
    ).length
  );

  outOfStockProducts = computed(() =>
    this.products().filter(product => product.stock <= 0).length
  );

  form: InventoryMovementRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadInventory();
  }

  private emptyForm(): InventoryMovementRequest {
    return {
      productId: 0,
      movementType: 'ENTRY',
      quantity: 1,
      reason: ''
    };
  }

  // Load products and movements simultaneously
  loadInventory(): void {
    this.loading.set(true);
    this.error.set('');

    forkJoin({
      products: this.inventoryService.getProducts(),
      movements: this.inventoryService.getMovements()
    }).subscribe({
      next: response => {
        this.products.set(response.products);
        this.movements.set(response.movements);

        this.loading.set(false);
      },
      error: err => {
        console.error('Error loading inventory:', err);

        this.error.set(
          'No fue posible actualizar el inventario. Intenta nuevamente.'
        );

        this.loading.set(false);
      }
    });
  }

  openCreateForm(): void {
    this.form = this.emptyForm();

    this.error.set('');
    this.message.set('');

    this.showForm.set(true);
  }

  closeForm(): void {
    this.showForm.set(false);
    this.form = this.emptyForm();
  }

  getMovementLabel(type: InventoryMovementType): string {
    switch (type) {
      case 'ENTRY':
        return 'Entrada';

      case 'EXIT':
        return 'Salida';

      case 'ADJUSTMENT':
        return 'Ajuste';

      default:
        return type;
    }
  }

  saveMovement(): void {
    this.error.set('');
    this.message.set('');

    if (
      !this.form.productId ||
      this.form.quantity == null ||
      !Number.isInteger(Number(this.form.quantity)) ||
      this.form.quantity === 0
    ) {
      this.error.set(
        'Selecciona un producto e ingresa una cantidad válida.'
      );
      return;
    }

    if (
      this.form.movementType !== 'ADJUSTMENT' &&
      this.form.quantity < 0
    ) {
      this.error.set(
        'Las entradas y salidas deben tener una cantidad positiva.'
      );
      return;
    }

    const selectedProduct = this.products().find(
      product => product.id === Number(this.form.productId)
    );

    if (!selectedProduct) {
      this.error.set('El producto seleccionado no existe.');
      return;
    }

    if (
      this.form.movementType === 'EXIT' &&
      this.form.quantity > selectedProduct.stock
    ) {
      this.error.set(
        'No hay existencias suficientes para esta salida.'
      );
      return;
    }

    const request: InventoryMovementRequest = {
      productId: Number(this.form.productId),
      movementType: this.form.movementType,
      quantity: Number(this.form.quantity),
      reason: this.form.reason.trim()
    };

    this.saving.set(true);

    this.inventoryService.registerMovement(request).subscribe({
      next: () => {
        this.saving.set(false);

        this.closeForm();

        this.message.set(
          'Movimiento de inventario registrado correctamente.'
        );

        // Automatically refresh products, stock indicators and history.
        this.loadInventory();
      },
      error: err => {
        console.error('Error registering movement:', err);

        this.saving.set(false);

        this.error.set(
          err.error?.message ||
          'No fue posible registrar el movimiento. Verifica la información.'
        );
      }
    });
  }
}
