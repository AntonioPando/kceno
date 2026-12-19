import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { SesionService } from './sesion.service';

/**
 * Añade `Authorization: Bearer <token>` a las peticiones a la API. Si la API responde 401 fuera del login
 * (token caducado o no válido), cierra la sesión y lleva a la pantalla de inicio de sesión.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith(environment.apiUrl)) {
    return next(req);
  }
  const sesion = inject(SesionService);
  const router = inject(Router);
  const esAuth = req.url.startsWith(`${environment.apiUrl}/auth/`);
  const token = esAuth ? null : sesion.token();
  const peticion = token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(peticion).pipe(
    catchError((error: unknown) => {
      if (!esAuth && error instanceof HttpErrorResponse && error.status === 401) {
        sesion.cerrar();
        router.navigate(['/login'], { queryParams: { caducada: 1, volver: router.url } });
      }
      return throwError(() => error);
    }),
  );
};
