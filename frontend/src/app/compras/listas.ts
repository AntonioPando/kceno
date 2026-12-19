import { DatePipe } from '@angular/common';
import { Component, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { CompraApi } from '../core/compra-api';
import { mensajeDeError } from '../core/errores';
import { EstadoListaCompra, ListaCompra } from '../core/modelos';

export const ESTADOS_LISTA: { valor: EstadoListaCompra; nombre: string }[] = [
  { valor: 'ACTIVA', nombre: 'Activas' },
  { valor: 'COMPLETADA', nombre: 'Completadas' },
  { valor: 'ARCHIVADA', nombre: 'Archivadas' },
];

@Component({
  selector: 'app-listas',
  imports: [FormsModule, RouterLink, DatePipe],
  template: `
    <div class="cabecera-pagina">
      <div>
        <h1>Listas de la compra</h1>
        <p class="subtitulo">Apunta lo que falta y, al volver de comprar, pásalo a la despensa.</p>
      </div>
    </div>

    <form class="tarjeta formulario-linea" (ngSubmit)="crear()">
      <input
        type="text"
        name="nombre"
        placeholder="Nueva lista, p. ej. Compra del sábado"
        aria-label="Nombre de la nueva lista"
        maxlength="100"
        [(ngModel)]="nombreNueva"
      />
      <button type="submit" class="boton" [disabled]="!nombreNueva.trim()">Crear lista</button>
    </form>

    <div class="pestanas" role="tablist">
      @for (e of estados; track e.valor) {
        <button
          type="button"
          role="tab"
          [class.activa]="estado() === e.valor"
          [attr.aria-selected]="estado() === e.valor"
          (click)="estado.set(e.valor)"
        >
          {{ e.nombre }}
        </button>
      }
      <button
        type="button"
        role="tab"
        [class.activa]="estado() === null"
        [attr.aria-selected]="estado() === null"
        (click)="estado.set(null)"
      >
        Todas
      </button>
    </div>

    @if (error()) {
      <p class="aviso aviso-error" role="alert">{{ error() }}</p>
    }

    <ul class="lista-tarjetas">
      @for (l of listas(); track l.id) {
        <li>
          <a class="tarjeta tarjeta-enlace" [routerLink]="['/listas', l.id]">
            <div class="fila-titulo">
              <strong>{{ l.nombre }}</strong>
              <span
                class="etiqueta"
                [class]="'etiqueta etiqueta-estado-' + l.estado.toLowerCase()"
                >{{ nombreEstado(l.estado) }}</span
              >
            </div>
            <div class="progreso" aria-hidden="true">
              <div
                class="progreso-barra"
                [style.width.%]="l.totalItems ? (100 * l.itemsComprados) / l.totalItems : 0"
              ></div>
            </div>
            <small class="ayuda">
              @if (l.totalItems === 0) {
                Sin productos
              } @else {
                {{ l.itemsComprados }} de {{ l.totalItems }} comprados
              }
              · creada el {{ l.createdAt | date: 'd MMM y' }}
            </small>
          </a>
        </li>
      } @empty {
        @if (!cargando()) {
          <li class="vacio">No hay listas {{ estado() ? 'en este estado' : 'todavía' }}.</li>
        }
      }
    </ul>
  `,
})
export class Listas {
  private readonly api = inject(CompraApi);
  private readonly router = inject(Router);

  protected readonly estados = ESTADOS_LISTA;
  protected readonly estado = signal<EstadoListaCompra | null>('ACTIVA');
  protected readonly listas = signal<ListaCompra[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  protected nombreNueva = '';

  constructor() {
    effect((onCleanup) => {
      this.cargando.set(true);
      const peticion = this.api.listas(this.estado()).subscribe({
        next: (listas) => {
          this.listas.set(listas);
          this.cargando.set(false);
        },
        error: (e) => {
          this.error.set(mensajeDeError(e));
          this.cargando.set(false);
        },
      });
      onCleanup(() => peticion.unsubscribe());
    });
  }

  nombreEstado(estado: EstadoListaCompra): string {
    return ESTADOS_LISTA.find((e) => e.valor === estado)?.nombre.replace(/s$/, '') ?? estado;
  }

  crear(): void {
    const nombre = this.nombreNueva.trim();
    if (!nombre) {
      return;
    }
    this.api.crear(nombre).subscribe({
      next: (lista) => this.router.navigate(['/listas', lista.id]),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
