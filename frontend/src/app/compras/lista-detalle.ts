import { DecimalPipe, NgTemplateOutlet } from '@angular/common';
import { Component, computed, effect, inject, input, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import {
  catchError,
  debounceTime,
  distinctUntilChanged,
  forkJoin,
  of,
  Subject,
  switchMap,
} from 'rxjs';
import { Dialogo } from '../compartido/dialogo';
import { CompraApi } from '../core/compra-api';
import { DespensaApi } from '../core/despensa-api';
import { mensajeDeError } from '../core/errores';
import {
  EstadoListaCompra,
  ItemLista,
  ListaCompra,
  Producto,
  Ubicacion,
  Unidad,
} from '../core/modelos';
import { ESTADOS_LISTA } from './listas';
import { PasarADespensa } from './pasar-a-despensa';

@Component({
  selector: 'app-lista-detalle',
  imports: [FormsModule, RouterLink, DecimalPipe, NgTemplateOutlet, Dialogo, PasarADespensa],
  template: `
    <p><a routerLink="/listas">← Listas de la compra</a></p>

    @if (error()) {
      <p class="aviso aviso-error" role="alert">{{ error() }}</p>
    }
    @if (exito(); as mensaje) {
      <p class="aviso aviso-exito" role="status">
        {{ mensaje }} <a routerLink="/despensa">Ver la despensa</a>
      </p>
    }

    @if (lista(); as l) {
      <div class="cabecera-pagina">
        @if (renombrando()) {
          <form class="formulario-linea" (ngSubmit)="renombrar()">
            <input
              type="text"
              name="nombre"
              aria-label="Nombre de la lista"
              maxlength="100"
              [(ngModel)]="nuevoNombre"
            />
            <button type="submit" class="boton boton-peque" [disabled]="!nuevoNombre.trim()">
              Guardar
            </button>
            <button
              type="button"
              class="boton boton-secundario boton-peque"
              (click)="renombrando.set(false)"
            >
              Cancelar
            </button>
          </form>
        } @else {
          <div>
            <h1>{{ l.nombre }}</h1>
            <p class="subtitulo">
              <span
                class="etiqueta"
                [class]="'etiqueta etiqueta-estado-' + l.estado.toLowerCase()"
                >{{ nombreEstado(l.estado) }}</span
              >
              {{ l.itemsComprados }} de {{ l.totalItems }} comprados
            </p>
          </div>
          <div class="acciones">
            <button
              type="button"
              class="boton boton-secundario boton-peque"
              (click)="empezarRenombrar(l)"
            >
              Renombrar
            </button>
            @if (l.estado === 'ARCHIVADA' || l.estado === 'COMPLETADA') {
              <button
                type="button"
                class="boton boton-secundario boton-peque"
                (click)="cambiarEstado('ACTIVA')"
              >
                Reactivar
              </button>
            }
            @if (l.estado === 'ACTIVA') {
              <button
                type="button"
                class="boton boton-secundario boton-peque"
                (click)="cambiarEstado('COMPLETADA')"
              >
                Marcar completada
              </button>
            }
            @if (l.estado !== 'ARCHIVADA') {
              <button
                type="button"
                class="boton boton-secundario boton-peque"
                (click)="cambiarEstado('ARCHIVADA')"
              >
                Archivar
              </button>
            }
            <button type="button" class="boton boton-peligro boton-peque" (click)="borrarLista(l)">
              Borrar lista
            </button>
          </div>
        }
      </div>

      <form class="tarjeta formulario-linea" (ngSubmit)="anadir()">
        <input
          type="text"
          name="nombre"
          placeholder="Añadir producto…"
          aria-label="Producto"
          list="sugerencias-item"
          maxlength="150"
          autocomplete="off"
          [ngModel]="nuevo.nombre"
          (ngModelChange)="nuevo.nombre = $event; textoBusqueda.next($event)"
        />
        <datalist id="sugerencias-item">
          @for (p of sugerencias(); track p.id) {
            <option [value]="p.nombre"></option>
          }
        </datalist>
        <input
          type="number"
          name="cantidad"
          class="campo-corto"
          placeholder="Cant."
          aria-label="Cantidad"
          min="0.01"
          step="any"
          [(ngModel)]="nuevo.cantidad"
        />
        <select name="unidad" aria-label="Unidad" [(ngModel)]="nuevo.unidadId">
          <option [ngValue]="null">Unidad</option>
          @for (u of unidades(); track u.id) {
            <option [ngValue]="u.id">{{ u.codigo }}</option>
          }
        </select>
        <button type="submit" class="boton" [disabled]="!nuevo.nombre.trim()">Añadir</button>
      </form>

      <ul class="lista-tarjetas lista-items">
        @for (item of pendientes(); track item.id) {
          <ng-container *ngTemplateOutlet="filaItem; context: { $implicit: item }" />
        } @empty {
          @if (l.totalItems === 0) {
            <li class="vacio">La lista está vacía. Añade lo que necesitas comprar.</li>
          } @else {
            <li class="vacio">¡Ya está todo comprado!</li>
          }
        }
      </ul>

      @if (comprados().length > 0) {
        <div class="cabecera-seccion">
          <h2>Comprado ({{ comprados().length }})</h2>
          <button type="button" class="boton" (click)="pasando.set(true)">
            Pasar a la despensa
          </button>
        </div>
        <ul class="lista-tarjetas lista-items">
          @for (item of comprados(); track item.id) {
            <ng-container *ngTemplateOutlet="filaItem; context: { $implicit: item }" />
          }
        </ul>
      }

      <ng-template #filaItem let-item>
        <li class="tarjeta fila-simple" [class.comprado]="item.comprado">
          <label class="campo-check">
            <input
              type="checkbox"
              [checked]="item.comprado"
              [attr.aria-label]="'Comprado: ' + item.nombre"
              (change)="alternarComprado(item)"
            />
            <span class="nombre-fila">{{ item.nombre }}</span>
          </label>
          @if (item.cantidad !== null) {
            <span class="ayuda"
              >{{ item.cantidad | number: '1.0-2' }} {{ item.unidad?.codigo ?? '' }}</span
            >
          } @else if (item.unidad) {
            <span class="ayuda">{{ item.unidad.codigo }}</span>
          }
          <span class="relleno"></span>
          <button
            type="button"
            class="boton-icono"
            [attr.aria-label]="'Quitar ' + item.nombre"
            (click)="quitar(item)"
          >
            ✕
          </button>
        </li>
      </ng-template>

      @if (pasando()) {
        <app-dialogo titulo="Pasar a la despensa" (cerrar)="pasando.set(false)">
          <app-pasar-a-despensa
            [lista]="l"
            [items]="comprados()"
            [ubicaciones]="ubicaciones()"
            (hecho)="pasado($event)"
            (cancelar)="pasando.set(false)"
          />
        </app-dialogo>
      }
    } @else if (!error()) {
      <p class="vacio">Cargando…</p>
    }
  `,
  styles: `
    .lista-items .comprado .nombre-fila {
      text-decoration: line-through;
      color: var(--color-texto-suave);
    }
  `,
})
export class ListaDetalle {
  private readonly compras = inject(CompraApi);
  private readonly despensa = inject(DespensaApi);
  private readonly router = inject(Router);

  /** Parámetro :id de la ruta. */
  readonly id = input.required<string>();

  protected readonly lista = signal<ListaCompra | null>(null);
  protected readonly unidades = signal<Unidad[]>([]);
  protected readonly ubicaciones = signal<Ubicacion[]>([]);
  protected readonly sugerencias = signal<Producto[]>([]);
  protected readonly error = signal<string | null>(null);
  protected readonly exito = signal<string | null>(null);
  protected readonly renombrando = signal(false);
  protected readonly pasando = signal(false);
  protected readonly textoBusqueda = new Subject<string>();
  protected nuevoNombre = '';
  protected nuevo: { nombre: string; cantidad: number | null; unidadId: number | null } = vacio();

  protected readonly pendientes = computed(
    () => this.lista()?.items.filter((i) => !i.comprado) ?? [],
  );
  protected readonly comprados = computed(
    () => this.lista()?.items.filter((i) => i.comprado) ?? [],
  );

  constructor() {
    effect((onCleanup) => {
      const id = Number(this.id());
      const peticion = forkJoin({
        lista: this.compras.lista(id),
        unidades: this.despensa.unidades(),
        ubicaciones: this.despensa.ubicaciones(),
      }).subscribe({
        next: ({ lista, unidades, ubicaciones }) => {
          this.lista.set(lista);
          this.unidades.set(unidades);
          this.ubicaciones.set(ubicaciones);
        },
        error: (e) => this.error.set(mensajeDeError(e, 'No se ha podido cargar la lista.')),
      });
      onCleanup(() => peticion.unsubscribe());
    });

    this.textoBusqueda
      .pipe(
        debounceTime(250),
        distinctUntilChanged(),
        switchMap((texto) =>
          texto.trim().length < 2
            ? of([] as Producto[])
            : this.despensa.productos(texto).pipe(catchError(() => of([] as Producto[]))),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((productos) => this.sugerencias.set(productos));
  }

  nombreEstado(estado: EstadoListaCompra): string {
    return ESTADOS_LISTA.find((e) => e.valor === estado)?.nombre.replace(/s$/, '') ?? estado;
  }

  anadir(): void {
    const lista = this.lista();
    const nombre = this.nuevo.nombre.trim();
    if (!lista || !nombre) {
      return;
    }
    const producto = this.sugerencias().find(
      (p) => p.nombre.toLocaleLowerCase('es') === nombre.toLocaleLowerCase('es'),
    );
    this.compras
      .anadirItem(lista.id, {
        productoId: producto?.id ?? null,
        nombre,
        cantidad: this.nuevo.cantidad || null,
        unidadId: this.nuevo.unidadId,
      })
      .subscribe({
        next: () => {
          this.nuevo = vacio();
          this.sugerencias.set([]);
          this.error.set(null);
          this.recargar();
        },
        error: (e) => this.error.set(mensajeDeError(e)),
      });
  }

  alternarComprado(item: ItemLista): void {
    const lista = this.lista();
    if (!lista) {
      return;
    }
    this.compras.marcarComprado(lista.id, item.id, !item.comprado).subscribe({
      next: () => this.recargar(),
      error: (e) => {
        this.error.set(mensajeDeError(e));
        this.recargar();
      },
    });
  }

  quitar(item: ItemLista): void {
    const lista = this.lista();
    if (!lista) {
      return;
    }
    this.compras.quitarItem(lista.id, item.id).subscribe({
      next: () => this.recargar(),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  empezarRenombrar(lista: ListaCompra): void {
    this.nuevoNombre = lista.nombre;
    this.renombrando.set(true);
  }

  renombrar(): void {
    const lista = this.lista();
    const nombre = this.nuevoNombre.trim();
    if (!lista || !nombre) {
      return;
    }
    this.compras.actualizar(lista.id, { nombre }).subscribe({
      next: (actualizada) => {
        this.lista.set(actualizada);
        this.renombrando.set(false);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  cambiarEstado(estado: EstadoListaCompra): void {
    const lista = this.lista();
    if (!lista) {
      return;
    }
    this.compras.actualizar(lista.id, { nombre: lista.nombre, estado }).subscribe({
      next: (actualizada) => this.lista.set(actualizada),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  borrarLista(lista: ListaCompra): void {
    if (!confirm(`¿Borrar la lista ${lista.nombre} con todo lo que tiene?`)) {
      return;
    }
    this.compras.borrar(lista.id).subscribe({
      next: () => this.router.navigate(['/listas']),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  pasado(resultado: { lista: ListaCompra; total: number }): void {
    this.pasando.set(false);
    this.lista.set(resultado.lista);
    this.error.set(null);
    this.exito.set(
      resultado.total === 1
        ? 'Se ha añadido 1 alimento a la despensa.'
        : `Se han añadido ${resultado.total} alimentos a la despensa.`,
    );
  }

  private recargar(): void {
    const lista = this.lista();
    if (!lista) {
      return;
    }
    this.compras.lista(lista.id).subscribe({
      next: (l) => this.lista.set(l),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}

function vacio(): { nombre: string; cantidad: number | null; unidadId: number | null } {
  return { nombre: '', cantidad: null, unidadId: null };
}
