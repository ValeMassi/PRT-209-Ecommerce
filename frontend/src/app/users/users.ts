
import {
  Component,
  OnInit,
  inject,
  ChangeDetectorRef
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import {
  UserService,
  User,
  UpdateUserRequest
} from './user.service';

@Component({
  selector: 'app-users',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './users.html',
  styleUrl: './users.scss'
})
export class Users implements OnInit {

  private readonly userService = inject(UserService);
  private readonly cdr = inject(ChangeDetectorRef);

  users: User[] = [];

  loading = false;
  saving = false;

  errorMessage = '';
  successMessage = '';

  searchTerm = '';
  statusFilter = 'ALL';

  showForm = false;
  selectedUser: User | null = null;

  form: UpdateUserRequest = this.emptyForm();

  ngOnInit(): void {
    this.loadUsers();
  }

  private emptyForm(): UpdateUserRequest {
    return {
      name: '',
      email: '',
      role: 'USER',
      active: true
    };
  }

  loadUsers(): void {
    this.loading = true;
    this.errorMessage = '';
    this.cdr.detectChanges();

    this.userService.getUsers().subscribe({
      next: response => {
        console.log('Users API response:', response);

        this.users = (Array.isArray(response) ? response : []).map(user => ({
          ...user,
          active: user.active === true
        }));

        this.loading = false;
        this.cdr.detectChanges();

        console.log('Total users:', this.totalUsers);
        console.log('Active users:', this.activeUsers);
        console.log('Inactive users:', this.inactiveUsers);
      },
      error: error => {
        console.error('Error loading users:', error);

        this.users = [];
        this.errorMessage = 'No fue posible cargar los usuarios.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  get filteredUsers(): User[] {
    const term = this.searchTerm.trim().toLowerCase();

    return this.users.filter(user => {
      const matchesSearch =
        user.name.toLowerCase().includes(term) ||
        user.email.toLowerCase().includes(term);

      const matchesStatus =
        this.statusFilter === 'ALL' ||
        (this.statusFilter === 'ACTIVE' && user.active) ||
        (this.statusFilter === 'INACTIVE' && !user.active);

      return matchesSearch && matchesStatus;
    });
  }

  get totalUsers(): number {
    return this.users.length;
  }

  get activeUsers(): number {
    return this.users.filter(user => user.active).length;
  }

  get inactiveUsers(): number {
    return this.users.filter(user => !user.active).length;
  }

  openEditForm(user: User): void {
    this.selectedUser = user;

    this.form = {
      name: user.name,
      email: user.email,
      role: user.role,
      active: user.active
    };

    this.errorMessage = '';
    this.successMessage = '';
    this.showForm = true;
  }

  closeForm(): void {
    this.showForm = false;
    this.selectedUser = null;
    this.form = this.emptyForm();
  }

  saveUser(): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.selectedUser) {
      return;
    }

    if (!this.form.name.trim()) {
      this.errorMessage = 'El nombre es obligatorio.';
      return;
    }

    if (!this.form.email.trim()) {
      this.errorMessage = 'El correo electrónico es obligatorio.';
      return;
    }

    const request: UpdateUserRequest = {
      name: this.form.name.trim(),
      email: this.form.email.trim(),
      role: this.form.role,
      active: this.form.active
    };

    this.saving = true;

    this.userService.updateUser(this.selectedUser.id, request).subscribe({
      next: updatedUser => {
        this.users = this.users.map(user =>
          user.id === updatedUser.id
            ? {
                ...updatedUser,
                active: updatedUser.active === true
              }
            : user
        );

        this.saving = false;
        this.closeForm();
        this.successMessage = 'Usuario actualizado correctamente.';
      },
      error: error => {
        console.error('Error updating user:', error);

        this.saving = false;

        this.errorMessage =
          error.error?.detail ||
          error.error?.message ||
          'No fue posible actualizar el usuario. Verifica los datos.';
      }
    });
  }

  toggleUserStatus(user: User): void {
    this.errorMessage = '';
    this.successMessage = '';

    if (user.active) {
      const confirmed = window.confirm(
        `¿Deseas desactivar al usuario ${user.name}?`
      );

      if (!confirmed) {
        return;
      }

      this.userService.deactivateUser(user.id).subscribe({
        next: () => {
          this.users = this.users.map(item =>
            item.id === user.id
              ? { ...item, active: false }
              : item
          );

          this.successMessage = 'Usuario desactivado correctamente.';
        },
        error: error => {
          console.error('Error deactivating user:', error);

          this.errorMessage =
            error.error?.detail ||
            error.error?.message ||
            'No fue posible desactivar el usuario.';
        }
      });

      return;
    }

    const request: UpdateUserRequest = {
      name: user.name,
      email: user.email,
      role: user.role,
      active: true
    };

    this.userService.updateUser(user.id, request).subscribe({
      next: updatedUser => {
        this.users = this.users.map(item =>
          item.id === updatedUser.id
            ? {
                ...updatedUser,
                active: updatedUser.active === true
              }
            : item
        );

        this.successMessage = 'Usuario activado correctamente.';
      },
      error: error => {
        console.error('Error activating user:', error);

        this.errorMessage =
          error.error?.detail ||
          error.error?.message ||
          'No fue posible activar el usuario.';
      }
    });
  }

  getRoleLabel(role: string): string {
    return role === 'ADMIN' ? 'Administrador' : 'Usuario';
  }

  trackByUserId(index: number, user: User): number {
    return user.id;
  }
}
