
import {
  Component,
  OnInit,
  inject,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';

import {
  OrderService,
  Order,
  CreateOrderRequest
} from './order.service';

import {
  CustomerService,
  Customer
} from '../customers/customer.service';

import {
  ProductService,
  Product
} from '../products/product.service';

interface OrderFormItem {
  productId: number | null;
  quantity: number;
}

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './orders.html',
  styleUrl: './orders.scss'
})
export class Orders implements OnInit {

  private readonly orderService = inject(OrderService);
  private readonly customerService = inject(CustomerService);
  private readonly productService = inject(ProductService);
  private readonly changeDetector = inject(ChangeDetectorRef);

  orders: Order[] = [];
  customers: Customer[] = [];
  products: Product[] = [];

  selectedCustomerId: number | null = null;
  randomOrder = false;

  orderItems: OrderFormItem[] = [
    { productId: null, quantity: 1 }
  ];

  selectedOrder: Order | null = null;

  loading = false;
  saving = false;
  showForm = false;

  errorMessage = '';
  successMessage = '';

  ngOnInit(): void {
    this.loadData();
  }

  loadData(): void {

    this.loading = true;
    this.errorMessage = '';

    forkJoin({
      orders: this.orderService.getOrders(),
      customers: this.customerService.getCustomers(),
      products: this.productService.getProducts()
    })
    .pipe(
      finalize(() => {
        this.loading = false;
        this.changeDetector.detectChanges();
      })
    )
    .subscribe({
      next: response => {

        this.orders = response.orders;

        this.customers = response.customers.map(customer => ({
          ...customer,
          active: customer.active === true
        }));

        this.products = response.products.map(product => ({
          ...product,
          active: product.active === true
        }));

        console.log('Orders loaded:', this.orders.length);
        console.log('Customers loaded:', this.customers.length);
        console.log('Products loaded:', this.products.length);

        this.changeDetector.detectChanges();
      },

      error: error => {

        console.error('Error loading orders module:', error);

        this.errorMessage =
          'No fue posible cargar la información del módulo.';

        this.changeDetector.detectChanges();
      }
    });
  }

  get activeCustomers(): Customer[] {
    return this.customers.filter(customer => customer.active);
  }

  get availableProducts(): Product[] {
    return this.products.filter(
      product => product.active && product.stock > 0
    );
  }

  get subtotalPreview(): number {
    return this.orderItems.reduce((total, item) => {

      const product = this.products.find(
        p => p.id === Number(item.productId)
      );

      if (!product || item.quantity <= 0) {
        return total;
      }

      return total + product.price * item.quantity;

    }, 0);
  }

  get totalOrders(): number {
    return this.orders.length;
  }

  get completedOrders(): number {
    return this.orders.filter(
      order => order.status === 'COMPLETED'
    ).length;
  }

  get totalSales(): number {
    return this.orders
      .filter(order => order.status === 'COMPLETED')
      .reduce(
        (total, order) => total + Number(order.total || 0),
        0
      );
  }

  getCustomerName(customerId: number): string {

    const customer = this.customers.find(
      item => item.id === customerId
    );

    return customer?.name ?? `Cliente #${customerId}`;
  }

  getProductName(productId: number): string {

    const product = this.products.find(
      item => item.id === productId
    );

    return product?.name ?? `Producto #${productId}`;
  }

  openForm(): void {

    this.resetForm();

    this.showForm = true;
    this.successMessage = '';
    this.errorMessage = '';
  }

  closeForm(): void {

    this.showForm = false;
    this.resetForm();
  }

  resetForm(): void {

    this.selectedCustomerId = null;
    this.randomOrder = false;

    this.orderItems = [
      { productId: null, quantity: 1 }
    ];
  }

  addItem(): void {

    this.orderItems.push({
      productId: null,
      quantity: 1
    });
  }

  removeItem(index: number): void {

    if (this.orderItems.length === 1) {
      return;
    }

    this.orderItems.splice(index, 1);
  }

  getProductStock(productId: number | null): number {

    if (productId === null) {
      return 0;
    }

    const product = this.products.find(
      item => item.id === Number(productId)
    );

    return product?.stock ?? 0;
  }

  getItemSubtotal(item: OrderFormItem): number {

    const product = this.products.find(
      p => p.id === Number(item.productId)
    );

    if (!product) {
      return 0;
    }

    return product.price * item.quantity;
  }

  validateOrder(): boolean {

    if (!this.selectedCustomerId) {
      this.errorMessage = 'Debes seleccionar un cliente.';
      return false;
    }

    if (this.orderItems.length === 0) {
      this.errorMessage = 'Debes agregar al menos un producto.';
      return false;
    }

    for (const item of this.orderItems) {

      if (!item.productId) {
        this.errorMessage =
          'Debes seleccionar todos los productos.';
        return false;
      }

      if (
        !Number.isInteger(Number(item.quantity)) ||
        item.quantity <= 0
      ) {
        this.errorMessage =
          'Las cantidades deben ser números enteros mayores que cero.';
        return false;
      }

      const product = this.products.find(
        p => p.id === Number(item.productId)
      );

      if (!product || !product.active) {
        this.errorMessage =
          'Uno de los productos seleccionados no está disponible.';
        return false;
      }

      if (item.quantity > product.stock) {
        this.errorMessage =
          `Stock insuficiente para ${product.name}. Disponible: ${product.stock}.`;

        return false;
      }
    }

    const productIds = this.orderItems.map(
      item => item.productId
    );

    if (new Set(productIds).size !== productIds.length) {
      this.errorMessage =
        'No puedes agregar el mismo producto más de una vez.';

      return false;
    }

    return true;
  }

  createOrder(): void {

    this.errorMessage = '';
    this.successMessage = '';

    if (!this.validateOrder()) {
      return;
    }

    const request: CreateOrderRequest = {
      customerId: Number(this.selectedCustomerId),
      randomOrder: this.randomOrder,
      items: this.orderItems.map(item => ({
        productId: Number(item.productId),
        quantity: Number(item.quantity)
      }))
    };

    this.saving = true;

    this.orderService.createOrder(request).subscribe({

      next: order => {

        this.saving = false;
        this.showForm = false;

        this.resetForm();

        this.selectedOrder = order;

        this.successMessage =
          `La orden #${order.id} fue creada correctamente.`;

        this.loadData();

        this.changeDetector.detectChanges();
      },

      error: error => {

        console.error('Error creating order:', error);

        this.saving = false;

        this.errorMessage =
          error.error?.message ??
          error.error?.error ??
          'No fue posible crear la orden. Verifica el inventario y los datos enviados.';

        this.changeDetector.detectChanges();
      }
    });
  }

  viewOrder(order: Order): void {

    this.orderService.getOrderById(order.id).subscribe({

      next: response => {

        this.selectedOrder = response;

        this.changeDetector.detectChanges();
      },

      error: error => {

        console.error('Error loading order details:', error);

        this.errorMessage =
          'No fue posible consultar el detalle de la orden.';

        this.changeDetector.detectChanges();
      }
    });
  }

  closeOrderDetail(): void {

    this.selectedOrder = null;
  }

  getStatusLabel(status: string): string {

    switch (status) {

      case 'COMPLETED':
        return 'Completada';

      case 'PENDING':
        return 'Pendiente';

      case 'CANCELLED':
        return 'Cancelada';

      default:
        return status;
    }
  }
}
