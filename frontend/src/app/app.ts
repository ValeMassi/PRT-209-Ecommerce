
import { Component, inject, signal } from '@angular/core';
import {
  NavigationEnd,
  Router,
  RouterOutlet,
  RouterLink,
  RouterLinkActive
} from '@angular/router';
import { filter } from 'rxjs';
import { AuthService } from './core/auth.service';

@Component({
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive
  ],
  selector: 'app-root',
  styleUrl: './app.scss',
  templateUrl: './app.html',
})
export class App {

  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  protected readonly title = signal('ecommerce-frontend');
  protected readonly isLoginPage = signal(true);

  constructor() {
    this.isLoginPage.set(this.router.url === '/login');

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd =>
          event instanceof NavigationEnd
        )
      )
      .subscribe(event => {
        this.isLoginPage.set(event.urlAfterRedirects === '/login');
      });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
