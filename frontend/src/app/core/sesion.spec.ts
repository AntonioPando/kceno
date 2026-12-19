import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter, Router } from '@angular/router';
import { environment } from '../../environments/environment';
import { authInterceptor } from './auth.interceptor';
import { AuthResponse } from './modelos';
import { SesionService } from './sesion.service';

const API = environment.apiUrl;

function respuesta(expiraEn = new Date(Date.now() + 3_600_000).toISOString()): AuthResponse {
  return {
    token: 'token-de-prueba',
    tipo: 'Bearer',
    expiraEn,
    usuario: { id: 1, email: 'ana@example.com', nombre: 'Ana', createdAt: '2026-12-19T10:00:00' },
  };
}

describe('SesionService y authInterceptor', () => {
  let http: HttpTestingController;

  function configurar() {
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  }

  beforeEach(() => localStorage.clear());
  afterEach(() => http.verify());

  it('guarda el token al iniciar sesión y lo envía en las peticiones a la API', () => {
    configurar();
    const sesion = TestBed.inject(SesionService);
    sesion.login('ana@example.com', 'secreta123').subscribe();
    const login = http.expectOne(`${API}/auth/login`);
    expect(login.request.headers.has('Authorization')).toBe(false);
    login.flush(respuesta());

    expect(sesion.usuario()?.nombre).toBe('Ana');
    expect(localStorage.getItem('kceno.sesion')).toContain('token-de-prueba');

    TestBed.inject(HttpClient).get(`${API}/existencias`).subscribe();
    const req = http.expectOne(`${API}/existencias`);
    expect(req.request.headers.get('Authorization')).toBe('Bearer token-de-prueba');
    req.flush([]);
  });

  it('recupera la sesión guardada y descarta una caducada', () => {
    localStorage.setItem('kceno.sesion', JSON.stringify(respuesta('2020-01-01T00:00:00Z')));
    configurar();
    expect(TestBed.inject(SesionService).estaIniciada()).toBe(false);
    expect(localStorage.getItem('kceno.sesion')).toBeNull();
  });

  it('cierra la sesión y va al login si la API responde 401', async () => {
    localStorage.setItem('kceno.sesion', JSON.stringify(respuesta()));
    configurar();
    const sesion = TestBed.inject(SesionService);
    const router = TestBed.inject(Router);
    const navegar = vi.spyOn(router, 'navigate').mockResolvedValue(true);
    expect(sesion.estaIniciada()).toBe(true);

    TestBed.inject(HttpClient)
      .get(`${API}/ubicaciones`)
      .subscribe({ error: () => {} });
    http
      .expectOne(`${API}/ubicaciones`)
      .flush({ detail: 'x' }, { status: 401, statusText: 'Unauthorized' });

    expect(sesion.estaIniciada()).toBe(false);
    expect(navegar).toHaveBeenCalledWith(
      ['/login'],
      expect.objectContaining({ queryParams: expect.objectContaining({ caducada: 1 }) }),
    );
  });
});
