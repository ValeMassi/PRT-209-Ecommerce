
import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { CommonModule, registerLocaleData } from '@angular/common';
import { FormsModule } from '@angular/forms';
import localeEsCo from '@angular/common/locales/es-CO';

import {
  ProductService,
  Product,
  ProductRequest
} from './product.service';

registerLocaleData(localeEsCo);

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.html',
  styleUrl: './products.scss'
})
export class Products implements OnInit {

  private readonly productService = inject(ProductService);

  // Component state
  products = signal<Product[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal('');
  message = signal('');
  showForm = signal(false);
  editingProduct = signal<Product | null>(null);

  // Form model
  form: ProductRequest = this.emptyForm();

// Summary indicators
activeProducts = computed(() =>
  this.products().filter(product => product.active).length
);

outOfStockProducts = computed(() =>
  this.products().filter(product => product.stock <= 0).length
);

  ngOnInit(): void {
    this.loadProducts();
  }

  private emptyForm(): ProductRequest {
    return {
      name: '',
      description: '',
      price: 0,
      stock: 0,
      active: true
    };
  }

  // Retrieve products
  loadProducts(): void {
    this.loading.set(true);
    this.error.set('');

    this.productService.getProducts().subscribe({
      next: response => {
        this.products.set(response);
        this.loading.set(false);
      },
      error: err => {
        console.error('Error loading products:', err);
        this.error.set('No fue posible cargar los productos.');
        this.loading.set(false);
      }
    });
  }

  // Open form to create a product
  openCreateForm(): void {
    this.form = this.emptyForm();
    this.editingProduct.set(null);
    this.message.set('');
    this.error.set('');
    this.showForm.set(true);
  }

  // Open form to edit a product
  openEditForm(product: Product): void {
    this.form = {
      name: product.name,
      description: product.description || '',
      price: Number(product.price),
      stock: product.stock,
      active: product.active
    };

    this.editingProduct.set(product);
    this.message.set('');
    this.error.set('');
    this.showForm.set(true);
  }

  // Close product form
  closeForm(): void {
    this.showForm.set(false);
    this.editingProduct.set(null);
    this.form = this.emptyForm();
  }

  // Create or update product
  saveProduct(): void {
    this.error.set('');
    this.message.set('');

    if (
      !this.form.name.trim() ||
      !Number.isFinite(Number(this.form.price)) ||
      this.form.price <= 0 ||
      !Number.isInteger(Number(this.form.stock)) ||
      this.form.stock < 0
    ) {
      this.error.set(
        'Verifica el nombre, el precio y la cantidad en inventario.'
      );
      return;
    }

    const productRequest: ProductRequest = {
      name: this.form.name.trim(),
      description: this.form.description.trim(),
      price: Number(this.form.price),
      stock: Number(this.form.stock),
      active: this.form.active
    };

    this.saving.set(true);

    const currentProduct = this.editingProduct();

    const request = currentProduct
      ? this.productService.updateProduct(
          currentProduct.id,
          productRequest
        )
      : this.productService.createProduct(productRequest);

    request.subscribe({
      next: () => {
        this.saving.set(false);
        this.closeForm();

        this.message.set(
          currentProduct
            ? 'Producto actualizado correctamente.'
            : '¡Producto registrado correctamente!'
        );

        this.loadProducts();
      },
      error: err => {
        console.error('Error saving product:', err);
        this.saving.set(false);
        this.error.set(
          'No fue posible guardar el producto. Verifica la información e intenta nuevamente.'
        );
      }
    });
  }

  // Activate or deactivate product
  toggleProductStatus(product: Product): void {
    const action = product.active ? 'desactivar' : 'activar';

    const confirmed = window.confirm(
      `¿Estás segura de que deseas ${action} el producto "${product.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.error.set('');
    this.message.set('');
    this.saving.set(true);

    const updatedProduct: ProductRequest = {
      name: product.name,
      description: product.description || '',
      price: Number(product.price),
      stock: product.stock,
      active: !product.active
    };

    this.productService.updateProduct(
      product.id,
      updatedProduct
    ).subscribe({
      next: () => {
        this.saving.set(false);

        this.message.set(
          updatedProduct.active
            ? 'Producto activado correctamente.'
            : 'Producto desactivado correctamente.'
        );

        this.loadProducts();
      },
      error: err => {
        console.error('Error updating product status:', err);
        this.saving.set(false);
        this.error.set('No fue posible cambiar el estado del producto.');
      }
    });
  }
}
