
import { HttpInterceptorFn } from '@angular/common/http';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const isAuthEndpoint =
    req.url.endsWith('/api/auth/login') ||
    req.url.endsWith('/api/auth/register');

  // Authentication endpoints do not require an existing token.
  if (isAuthEndpoint) {
    return next(req);
  }

  const token = sessionStorage.getItem('access_token');

  if (token && req.url.startsWith('http://localhost:8080/api/')) {
    const authenticatedRequest = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    return next(authenticatedRequest);
  }

  return next(req);
};
