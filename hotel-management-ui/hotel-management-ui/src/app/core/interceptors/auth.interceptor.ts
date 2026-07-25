import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { TokenStorageService } from '../services/token-storage.service';

export const jwtInterceptor: HttpInterceptorFn = (req, next) => {
  const tokenStorageService = inject(TokenStorageService);
  const accessToken = tokenStorageService.getAccessToken();

  const isAuthRoute = req.url.includes('/api/v1/auth/login') || req.url.includes('/api/v1/auth/refresh');

  if (isAuthRoute || !accessToken) {
    return next(req);
  }

  const authRequest = req.clone({
    setHeaders: {
      Authorization: `Bearer ${accessToken}`
    }
  });

  return next(authRequest);
};
