import { HttpErrorResponse } from '@angular/common/http';

/**
 * El backend responde los errores en formato problem+json ({ detail, errores }).
 * Devuelve un texto que se puede enseñar tal cual al usuario.
 */
export function mensajeDeError(
  error: unknown,
  porDefecto = 'Algo ha ido mal. Inténtalo de nuevo.',
): string {
  if (!(error instanceof HttpErrorResponse)) {
    return porDefecto;
  }
  if (error.status === 0) {
    return 'No se puede conectar con el servidor. Comprueba que el backend está arrancado.';
  }
  const cuerpo = error.error as { detail?: string; errores?: Record<string, string> } | null;
  const campos = erroresDeCampo(error);
  if (Object.keys(campos).length > 0) {
    return Object.entries(campos)
      .map(([campo, mensaje]) => `${campo}: ${mensaje}`)
      .join('. ');
  }
  if (cuerpo && typeof cuerpo === 'object' && typeof cuerpo.detail === 'string' && cuerpo.detail) {
    return cuerpo.detail;
  }
  return porDefecto;
}

/** Mensajes de validación por campo (propiedad `errores` del problem+json). */
export function erroresDeCampo(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse && error.error && typeof error.error === 'object') {
    const errores = (error.error as { errores?: unknown }).errores;
    if (errores && typeof errores === 'object') {
      return errores as Record<string, string>;
    }
  }
  return {};
}
