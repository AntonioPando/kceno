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
  if (error.status === 404) {
    // Un 404 sin `detail` no viene de la API de Kceno sino de Spring: la ruta no existe en el backend arrancado.
    return 'El servidor no reconoce esta operación (404). Comprueba que el backend está actualizado y reinícialo.';
  }
  if (error.status >= 500) {
    return 'El servidor ha tenido un error. Revisa el log del backend.';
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
