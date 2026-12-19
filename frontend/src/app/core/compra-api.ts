import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import {
  EstadoListaCompra,
  ItemLista,
  ItemListaRequest,
  ListaCompra,
  ListaCompraRequest,
  PasarADespensaRequest,
  PasarADespensaResponse,
} from './modelos';

/** Listas de la compra del usuario y sus items. */
@Injectable({ providedIn: 'root' })
export class CompraApi {
  private readonly http = inject(HttpClient);
  private readonly url = `${environment.apiUrl}/listas-compra`;

  listas(estado?: EstadoListaCompra | null): Observable<ListaCompra[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<ListaCompra[]>(this.url, { params });
  }

  lista(id: number): Observable<ListaCompra> {
    return this.http.get<ListaCompra>(`${this.url}/${id}`);
  }

  crear(nombre: string): Observable<ListaCompra> {
    return this.http.post<ListaCompra>(this.url, { nombre });
  }

  actualizar(id: number, datos: ListaCompraRequest): Observable<ListaCompra> {
    return this.http.put<ListaCompra>(`${this.url}/${id}`, datos);
  }

  borrar(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }

  anadirItem(listaId: number, datos: ItemListaRequest): Observable<ItemLista> {
    return this.http.post<ItemLista>(`${this.url}/${listaId}/items`, datos);
  }

  actualizarItem(listaId: number, itemId: number, datos: ItemListaRequest): Observable<ItemLista> {
    return this.http.put<ItemLista>(`${this.url}/${listaId}/items/${itemId}`, datos);
  }

  marcarComprado(listaId: number, itemId: number, comprado: boolean): Observable<ItemLista> {
    return this.http.put<ItemLista>(`${this.url}/${listaId}/items/${itemId}/comprado`, {
      comprado,
    });
  }

  quitarItem(listaId: number, itemId: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${listaId}/items/${itemId}`);
  }

  pasarADespensa(
    listaId: number,
    datos: PasarADespensaRequest,
  ): Observable<PasarADespensaResponse> {
    return this.http.post<PasarADespensaResponse>(`${this.url}/${listaId}/pasar-a-despensa`, datos);
  }
}
