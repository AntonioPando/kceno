import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable, shareReplay } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  Categoria,
  Existencia,
  ExistenciaRequest,
  FiltroExistencias,
  Producto,
  TipoUbicacion,
  Ubicacion,
  Unidad,
} from './modelos';

/** Catálogos, ubicaciones y existencias del usuario. */
@Injectable({ providedIn: 'root' })
export class DespensaApi {
  private readonly http = inject(HttpClient);
  private readonly url = environment.apiUrl;

  // Las unidades y categorías son comunes a todos y no cambian: se piden una vez.
  private readonly unidades$ = this.http.get<Unidad[]>(`${this.url}/unidades`).pipe(shareReplay(1));
  private readonly categorias$ = this.http
    .get<Categoria[]>(`${this.url}/categorias`)
    .pipe(shareReplay(1));

  unidades(): Observable<Unidad[]> {
    return this.unidades$;
  }

  categorias(): Observable<Categoria[]> {
    return this.categorias$;
  }

  productos(q?: string): Observable<Producto[]> {
    const params = q?.trim() ? new HttpParams().set('q', q.trim()) : undefined;
    return this.http.get<Producto[]>(`${this.url}/productos`, { params });
  }

  ubicaciones(): Observable<Ubicacion[]> {
    return this.http.get<Ubicacion[]>(`${this.url}/ubicaciones`);
  }

  crearUbicacion(nombre: string, tipo: TipoUbicacion): Observable<Ubicacion> {
    return this.http.post<Ubicacion>(`${this.url}/ubicaciones`, { nombre, tipo });
  }

  actualizarUbicacion(id: number, nombre: string, tipo: TipoUbicacion): Observable<Ubicacion> {
    return this.http.put<Ubicacion>(`${this.url}/ubicaciones/${id}`, { nombre, tipo });
  }

  borrarUbicacion(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/ubicaciones/${id}`);
  }

  existencias(filtro: FiltroExistencias = {}): Observable<Existencia[]> {
    let params = new HttpParams();
    for (const [clave, valor] of Object.entries(filtro)) {
      if (valor !== null && valor !== undefined && valor !== '') {
        params = params.set(clave, String(valor));
      }
    }
    return this.http.get<Existencia[]>(`${this.url}/existencias`, { params });
  }

  crearExistencia(datos: ExistenciaRequest): Observable<Existencia> {
    return this.http.post<Existencia>(`${this.url}/existencias`, datos);
  }

  /** Reemplaza la existencia entera con los datos enviados. */
  actualizarExistencia(id: number, datos: ExistenciaRequest): Observable<Existencia> {
    return this.http.put<Existencia>(`${this.url}/existencias/${id}`, datos);
  }

  borrarExistencia(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/existencias/${id}`);
  }
}
