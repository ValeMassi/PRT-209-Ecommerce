
import { Component, inject, signal, computed } from '@angular/core';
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
  protected readonly currentUser = signal(this.authService.getCurrentUser());

  protected readonly isAdmin = computed(
    () => this.currentUser()?.role?.toUpperCase() === 'ADMIN'
  );

  protected readonly userName = computed(
    () => this.currentUser()?.name ?? 'Usuario'
  );

  protected readonly userRole = computed(
    () => this.currentUser()?.role?.toUpperCase() ?? ''
  );

  protected readonly userInitials = computed(() => {
    const name = this.userName();

    return name
      .split(' ')
      .filter(part => part.length > 0)
      .slice(0, 2)
      .map(part => part.charAt(0).toUpperCase())
      .join('');
  });

  constructor() {
    this.updateUserInformation();
    this.isLoginPage.set(this.router.url === '/login');

    this.router.events
      .pipe(
        filter((event): event is NavigationEnd =>
          event instanceof NavigationEnd
        )
      )
      .subscribe(event => {
        this.isLoginPage.set(event.urlAfterRedirects === '/login');
        this.updateUserInformation();
      });
  }

  private updateUserInformation(): void {
    this.currentUser.set(this.authService.getCurrentUser());
  }

  logout(): void {
    this.authService.logout();
    this.currentUser.set(null);
    this.router.navigate(['/login']);
  }
}
