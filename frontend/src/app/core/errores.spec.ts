import { HttpErrorResponse } from '@angular/common/http';
import { erroresDeCampo, mensajeDeError } from './errores';

describe('errores', () => {
  it('usa el detail del problem+json', () => {
    const e = new HttpErrorResponse({
      status: 409,
      error: { detail: 'Ese email ya está registrado' },
    });
    expect(mensajeDeError(e)).toBe('Ese email ya está registrado');
  });

  it('junta los errores de validación por campo', () => {
    const e = new HttpErrorResponse({
      status: 400,
      error: { detail: 'Hay campos no válidos', errores: { password: 'tamaño entre 8 y 72' } },
    });
    expect(erroresDeCampo(e)).toEqual({ password: 'tamaño entre 8 y 72' });
    expect(mensajeDeError(e)).toBe('password: tamaño entre 8 y 72');
  });

  it('avisa cuando no hay conexión con el backend', () => {
    expect(mensajeDeError(new HttpErrorResponse({ status: 0 }))).toContain('No se puede conectar');
  });

  it('usa el texto por defecto si no sabe nada más', () => {
    expect(mensajeDeError(new Error('x'), 'Fallo')).toBe('Fallo');
  });
});
