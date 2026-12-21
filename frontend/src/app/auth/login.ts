
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule],
  template: `
    <div class="login-container">
      <div class="login-card">

        <div class="brand-icon">P</div>

        <h1>PRT209 Commerce</h1>
        <p>Ingresa tus credenciales para continuar</p>

        <form (ngSubmit)="login()">

          <label>Correo electrónico</label>
          <input
            type="email"
            name="email"
            [(ngModel)]="email"
            placeholder="admin@ecommerce.com"
            required
          />

          <label>Contraseña</label>
          <input
            type="password"
            name="password"
            [(ngModel)]="password"
            placeholder="Ingresa tu contraseña"
            required
          />

          @if (error()) {
            <div class="error-message">{{ error() }}</div>
          }

          <button type="submit" [disabled]="loading()">
            {{ loading() ? 'Ingresando...' : 'Iniciar sesión' }}
          </button>

        </form>

        <small>PRT-209 Ecommerce · Panel administrativo</small>

      </div>
    </div>
  `,
  styles: [`
    .login-container {
      min-height: 100vh;
      display: grid;
      place-items: center;
      background: #f3f5f9;
      padding: 20px;
    }

    .login-card {
      width: 100%;
      max-width: 400px;
      background: white;
      padding: 38px;
      border-radius: 14px;
      box-shadow: 0 8px 30px rgba(20, 35, 55, 0.08);
    }

    .brand-icon {
      width: 52px;
      height: 52px;
      display: grid;
      place-items: center;
      background: #3478f6;
      color: white;
      font-size: 25px;
      font-weight: bold;
      border-radius: 12px;
      margin-bottom: 22px;
    }

    h1 {
      color: #263247;
      font-size: 23px;
      margin: 0 0 8px;
    }

    p {
      color: #8994a5;
      font-size: 13px;
      margin-bottom: 28px;
    }

    label {
      display: block;
      color: #455267;
      font-size: 13px;
      font-weight: 600;
      margin: 18px 0 8px;
    }

    input {
      width: 100%;
      box-sizing: border-box;
      padding: 12px;
      border: 1px solid #dfe4ec;
      border-radius: 8px;
      outline: none;
      font-size: 14px;
    }

    input:focus {
      border-color: #3478f6;
    }

    button {
      width: 100%;
      padding: 13px;
      margin-top: 24px;
      border: none;
      border-radius: 8px;
      background: #3478f6;
      color: white;
      font-weight: 600;
      cursor: pointer;
    }

    button:disabled {
      opacity: 0.6;
      cursor: not-allowed;
    }

    .error-message {
      margin-top: 15px;
      padding: 10px;
      border-radius: 7px;
      background: #fff0f0;
      color: #c0392b;
      font-size: 13px;
    }

    small {
      display: block;
      text-align: center;
      color: #9aa4b2;
      margin-top: 25px;
      font-size: 11px;
    }
  `]
})
export class Login {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';

  loading = signal(false);
  error = signal('');

  login(): void {
    this.loading.set(true);
    this.error.set('');

    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({
      next: () => {
        this.loading.set(false);
        this.router.navigate(['/dashboard']);
      },
      error: () => {
        this.loading.set(false);
        this.error.set('No fue posible iniciar sesión. Verifica tus credenciales.');
      }
    });
  }
}
