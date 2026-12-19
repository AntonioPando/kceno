import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { SesionService } from './sesion.service';

/** Solo con sesión iniciada; si no, al login recordando a dónde se quería ir. */
export const autenticadoGuard: CanActivateFn = (_route, state) => {
  const sesion = inject(SesionService);
  return sesion.estaIniciada()
    ? true
    : inject(Router).createUrlTree(['/login'], { queryParams: { volver: state.url } });
};

/** Login y registro: con sesión ya iniciada no tienen sentido y se va a la despensa. */
export const invitadoGuard: CanActivateFn = () => {
  const sesion = inject(SesionService);
  return sesion.estaIniciada() ? inject(Router).createUrlTree(['/despensa']) : true;
};
