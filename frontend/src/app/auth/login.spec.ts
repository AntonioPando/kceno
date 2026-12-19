import { destinoSeguro } from './login';

describe('destinoSeguro', () => {
  it('vuelve a una ruta interna', () => {
    expect(destinoSeguro('/listas/3')).toBe('/listas/3');
  });

  it('no deja salir de la aplicación ni volver al login', () => {
    expect(destinoSeguro(undefined)).toBe('/despensa');
    expect(destinoSeguro('https://otra-web.com')).toBe('/despensa');
    expect(destinoSeguro('//otra-web.com')).toBe('/despensa');
    expect(destinoSeguro('/login?caducada=1')).toBe('/despensa');
  });
});
