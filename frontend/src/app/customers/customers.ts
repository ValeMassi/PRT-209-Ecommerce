
import { Component, inject, signal, computed, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  CustomerService,
  Customer,
  CustomerRequest
} from './customer.service';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './customers.html',
  styleUrl: './customers.scss'
})
export class Customers implements OnInit {

  private readonly customerService = inject(CustomerService);

  customers = signal<Customer[]>([]);
  loading = signal(false);
  saving = signal(false);
  error = signal('');
  message = signal('');

  showForm = signal(false);
  editingCustomer = signal<Customer | null>(null);

  // Summary indicators
  totalCustomers = computed(() => this.customers().length);

  activeCustomers = computed(() =>
    this.customers().filter(customer => customer.active === true).length
  );

  inactiveCustomers = computed(() =>
    this.customers().filter(customer => customer.active === false).length
  );

  form: CustomerRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadCustomers();
  }

  private emptyForm(): CustomerRequest {
    return {
      name: '',
      documentNumber: '',
      email: null,
      phone: null,
      active: true
    };
  }

  // Retrieve customers
  loadCustomers(): void {
    this.loading.set(true);
    this.error.set('');

    this.customerService.getCustomers().subscribe({
      next: response => {

        console.log('Customers API response:', response);

        const normalizedCustomers: Customer[] = response.map(customer => ({
          ...customer,
          active: customer.active === true
        }));

        this.customers.set(normalizedCustomers);

        console.log('Total customers:', this.totalCustomers());
        console.log('Active customers:', this.activeCustomers());
        console.log('Inactive customers:', this.inactiveCustomers());

        this.loading.set(false);
      },
      error: err => {
        console.error('Error loading customers:', err);

        this.error.set('No fue posible cargar los clientes.');
        this.loading.set(false);
      }
    });
  }

  // Open create form
  openCreateForm(): void {
    this.form = this.emptyForm();
    this.editingCustomer.set(null);
    this.error.set('');
    this.message.set('');
    this.showForm.set(true);
  }

  // Open edit form
  openEditForm(customer: Customer): void {
    this.form = {
      name: customer.name,
      documentNumber: customer.documentNumber,
      email: customer.email || '',
      phone: customer.phone || '',
      active: customer.active
    };

    this.editingCustomer.set(customer);
    this.error.set('');
    this.message.set('');
    this.showForm.set(true);
  }

  // Close form
  closeForm(): void {
    this.showForm.set(false);
    this.editingCustomer.set(null);
    this.form = this.emptyForm();
  }

  // Create or update customer
  saveCustomer(): void {
    this.error.set('');
    this.message.set('');

    if (
      !this.form.name.trim() ||
      !this.form.documentNumber.trim()
    ) {
      this.error.set('El nombre y el documento son obligatorios.');
      return;
    }

    const request: CustomerRequest = {
      name: this.form.name.trim(),
      documentNumber: this.form.documentNumber.trim(),
      email: this.form.email?.trim() || null,
      phone: this.form.phone?.trim() || null,
      active: this.form.active
    };

    const currentCustomer = this.editingCustomer();

    this.saving.set(true);

    const operation = currentCustomer
      ? this.customerService.updateCustomer(currentCustomer.id, request)
      : this.customerService.createCustomer(request);

    operation.subscribe({
      next: () => {
        this.saving.set(false);
        this.closeForm();

        this.message.set(
          currentCustomer
            ? 'Cliente actualizado correctamente.'
            : 'Cliente registrado correctamente.'
        );

        this.loadCustomers();
      },
      error: err => {
        console.error('Error saving customer:', err);

        this.saving.set(false);

        this.error.set(
          err.error?.message ||
          'No fue posible guardar el cliente. Verifica la información.'
        );
      }
    });
  }

  // Activate or deactivate customer
  toggleCustomerStatus(customer: Customer): void {
    const action = customer.active ? 'desactivar' : 'activar';

    const confirmed = window.confirm(
      `¿Deseas ${action} al cliente "${customer.name}"?`
    );

    if (!confirmed) {
      return;
    }

    this.error.set('');
    this.message.set('');
    this.saving.set(true);

    const request: CustomerRequest = {
      name: customer.name,
      documentNumber: customer.documentNumber,
      email: customer.email,
      phone: customer.phone,
      active: !customer.active
    };

    this.customerService.updateCustomer(customer.id, request).subscribe({
      next: () => {
        this.saving.set(false);

        this.message.set(
          request.active
            ? 'Cliente activado correctamente.'
            : 'Cliente desactivado correctamente.'
        );

        this.loadCustomers();
      },
      error: err => {
        console.error('Error updating customer:', err);

        this.saving.set(false);
        this.error.set('No fue posible cambiar el estado del cliente.');
      }
    });
  }
}
