import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth-service';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const accessToken = authService.getAccessToken();

  if (!accessToken || request.url.includes('/api/v1/auth/')) {
    return next(request);
  }

  const authRequest = request.clone({
    setHeaders: {
      Authorization: `${authService.getTokenType() || 'Bearer'} ${accessToken}`
    }
  });

  return next(authRequest).pipe(
    catchError((error: HttpErrorResponse) => {
      if ((error.status === 401 || error.status === 403) && !request.url.includes('/api/v1/auth/')) {
        authService.logout();
        if (router.url !== '/login') {
          router.navigateByUrl('/login');
        }
      }

      return throwError(() => error);
    })
  );
};
