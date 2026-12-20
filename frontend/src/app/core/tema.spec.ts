import { TestBed } from '@angular/core/testing';
import { CLAVE_TEMA, TemaService } from './tema.service';

describe('TemaService', () => {
  beforeEach(() => {
    localStorage.clear();
    document.documentElement.removeAttribute('data-tema');
    TestBed.resetTestingModule();
  });

  it('sigue al sistema si no hay nada guardado', () => {
    const servicio = TestBed.inject(TemaService);
    expect(servicio.tema()).toBe('sistema');
    expect(document.documentElement.hasAttribute('data-tema')).toBe(false);
  });

  it('aplica y guarda el tema oscuro', () => {
    const servicio = TestBed.inject(TemaService);
    servicio.elegir('oscuro');
    expect(servicio.tema()).toBe('oscuro');
    expect(document.documentElement.getAttribute('data-tema')).toBe('oscuro');
    expect(localStorage.getItem(CLAVE_TEMA)).toBe('oscuro');
  });

  it('recupera el tema guardado al arrancar', () => {
    localStorage.setItem(CLAVE_TEMA, 'claro');
    const servicio = TestBed.inject(TemaService);
    expect(servicio.tema()).toBe('claro');
    expect(document.documentElement.getAttribute('data-tema')).toBe('claro');
  });

  it('volver a "sistema" borra la preferencia y el atributo', () => {
    const servicio = TestBed.inject(TemaService);
    servicio.elegir('oscuro');
    servicio.elegir('sistema');
    expect(localStorage.getItem(CLAVE_TEMA)).toBeNull();
    expect(document.documentElement.hasAttribute('data-tema')).toBe(false);
  });

  it('ignora un valor guardado que no es un tema', () => {
    localStorage.setItem(CLAVE_TEMA, 'morado');
    expect(TestBed.inject(TemaService).tema()).toBe('sistema');
  });
});
