import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthResponse, Usuario } from './modelos';

const CLAVE = 'kceno.sesion';

/**
 * Guarda el JWT que devuelven el registro y el login. La sesión sobrevive a recargar la página
 * (localStorage) y se descarta sola cuando pasa la fecha `expiraEn`.
 */
@Injectable({ providedIn: 'root' })
export class SesionService {
  private readonly http = inject(HttpClient);
  private readonly sesion = signal<AuthResponse | null>(leerGuardada());

  readonly usuario = computed<Usuario | null>(() => this.sesion()?.usuario ?? null);

  /** El token si la sesión sigue vigente; si ha caducado, cierra la sesión y devuelve null. */
  token(): string | null {
    const actual = this.sesion();
    if (!actual) {
      return null;
    }
    if (haCaducado(actual)) {
      this.cerrar();
      return null;
    }
    return actual.token;
  }

  estaIniciada(): boolean {
    return this.token() !== null;
  }

  login(email: string, password: string): Observable<Usuario> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/login`, { email, password })
      .pipe(
        tap((respuesta) => this.guardar(respuesta)),
        map((respuesta) => respuesta.usuario),
      );
  }

  registro(nombre: string, email: string, password: string): Observable<Usuario> {
    return this.http
      .post<AuthResponse>(`${environment.apiUrl}/auth/registro`, { nombre, email, password })
      .pipe(
        tap((respuesta) => this.guardar(respuesta)),
        map((respuesta) => respuesta.usuario),
      );
  }

  cerrar(): void {
    localStorage.removeItem(CLAVE);
    this.sesion.set(null);
  }

  private guardar(respuesta: AuthResponse): void {
    localStorage.setItem(CLAVE, JSON.stringify(respuesta));
    this.sesion.set(respuesta);
  }
}

function haCaducado(sesion: AuthResponse): boolean {
  const expira = Date.parse(sesion.expiraEn);
  return Number.isNaN(expira) || expira <= Date.now();
}

function leerGuardada(): AuthResponse | null {
  try {
    const texto = localStorage.getItem(CLAVE);
    if (!texto) {
      return null;
    }
    const sesion = JSON.parse(texto) as AuthResponse;
    if (!sesion?.token || haCaducado(sesion)) {
      localStorage.removeItem(CLAVE);
      return null;
    }
    return sesion;
  } catch {
    localStorage.removeItem(CLAVE);
    return null;
  }
}
