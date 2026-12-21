
import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  userId: number;
  name: string;
  email: string;
  role: string;
  tokenType: string;
}

export interface CurrentUser {
  userId: number;
  name: string;
  email: string;
  role: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/auth';

  login(credentials: LoginRequest): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${this.apiUrl}/login`, credentials)
      .pipe(
        tap(response => {
          sessionStorage.setItem('access_token', response.token);

          sessionStorage.setItem('current_user', JSON.stringify({
            userId: response.userId,
            name: response.name,
            email: response.email,
            role: response.role
          }));
        })
      );
  }

  logout(): void {
    sessionStorage.removeItem('access_token');
    sessionStorage.removeItem('current_user');
  }

  isAuthenticated(): boolean {
    return !!sessionStorage.getItem('access_token');
  }

  getCurrentUser(): CurrentUser | null {
    const user = sessionStorage.getItem('current_user');

    if (!user) {
      return null;
    }

    try {
      return JSON.parse(user) as CurrentUser;
    } catch {
      return null;
    }
  }

  getRole(): string {
    return this.getCurrentUser()?.role?.toUpperCase() ?? '';
  }

  isAdmin(): boolean {
    return this.getRole() === 'ADMIN';
  }
}
