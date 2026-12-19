import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed, toObservable } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { catchError, debounceTime, forkJoin, of, switchMap, tap } from 'rxjs';
import { Caducidad } from '../compartido/caducidad';
import { Dialogo } from '../compartido/dialogo';
import { DespensaApi } from '../core/despensa-api';
import { mensajeDeError } from '../core/errores';
import { estadoCaducidad, fechaISO, sumarDias } from '../core/fechas';
import { Categoria, Existencia, iconoUbicacion, Ubicacion, Unidad } from '../core/modelos';
import { ExistenciaForm } from './existencia-form';

/** Días hacia delante que cuenta el filtro "Caduca pronto". */
const DIAS_PRONTO = 7;

@Component({
  selector: 'app-despensa',
  imports: [FormsModule, DecimalPipe, RouterLink, Caducidad, Dialogo, ExistenciaForm],
  template: `
    <div class="cabecera-pagina">
      <div>
        <h1>Despensa</h1>
        <p class="subtitulo">
          {{ existencias().length }} {{ existencias().length === 1 ? 'alimento' : 'alimentos' }}
          @if (caducados() > 0) {
            ·
            <span class="texto-peligro"
              >{{ caducados() }} caducado{{ caducados() === 1 ? '' : 's' }}</span
            >
          }
          @if (pronto() > 0) {
            ·
            <span class="texto-aviso"
              >{{ pronto() }} caduca{{ pronto() === 1 ? '' : 'n' }} en 3 días o menos</span
            >
          }
        </p>
      </div>
      <button type="button" class="boton" (click)="abrirNueva()">+ Añadir alimento</button>
    </div>

    <div class="filtros">
      <input
        type="search"
        placeholder="Buscar alimento…"
        aria-label="Buscar alimento"
        [ngModel]="busqueda()"
        (ngModelChange)="busqueda.set($event)"
      />
      <select
        aria-label="Ubicación"
        [ngModel]="ubicacionId()"
        (ngModelChange)="ubicacionId.set($event)"
      >
        <option [ngValue]="null">Todas las ubicaciones</option>
        @for (u of ubicaciones(); track u.id) {
          <option [ngValue]="u.id">{{ icono(u) }} {{ u.nombre }}</option>
        }
      </select>
      <label class="campo-check">
        <input type="checkbox" [ngModel]="soloPronto()" (ngModelChange)="soloPronto.set($event)" />
        <span>Caduca en {{ diasPronto }} días o antes</span>
      </label>
    </div>

    @if (error()) {
      <p class="aviso aviso-error" role="alert">{{ error() }}</p>
    }

    @if (cargando() && existencias().length === 0) {
      <p class="vacio">Cargando…</p>
    } @else if (existencias().length === 0) {
      <div class="vacio">
        @if (hayFiltros()) {
          <p>No hay alimentos que coincidan con el filtro.</p>
        } @else {
          <p>Tu despensa está vacía.</p>
          <p>
            Añade lo que tienes en casa o pasa lo que compres desde una
            <a routerLink="/listas">lista de la compra</a>.
          </p>
        }
      </div>
    } @else {
      <ul class="lista-tarjetas" [class.cargando]="cargando()">
        @for (e of existencias(); track e.id) {
          <li class="tarjeta fila-existencia">
            <div class="principal">
              <strong>{{ e.producto.categoria?.icono ?? '' }} {{ e.producto.nombre }}</strong>
              <span class="cantidad">{{ e.cantidad | number: '1.0-2' }} {{ e.unidad.codigo }}</span>
              @if (e.abierto) {
                <span class="etiqueta etiqueta-neutra">Abierto</span>
              }
            </div>
            <div class="detalles">
              <span class="ubicacion">{{
                e.ubicacion ? icono(e.ubicacion) + ' ' + e.ubicacion.nombre : 'Sin ubicación'
              }}</span>
              <app-caducidad [fecha]="e.fechaCaducidad" />
              @if (e.notas) {
                <span class="notas">{{ e.notas }}</span>
              }
            </div>
            <div class="acciones-fila">
              <button type="button" class="boton boton-secundario boton-peque" (click)="editar(e)">
                Editar
              </button>
              <button type="button" class="boton boton-peligro boton-peque" (click)="borrar(e)">
                Borrar
              </button>
            </div>
          </li>
        }
      </ul>
    }

    @if (formulario(); as f) {
      <app-dialogo
        [titulo]="f.existencia ? 'Editar ' + f.existencia.producto.nombre : 'Añadir alimento'"
        (cerrar)="formulario.set(null)"
      >
        <app-existencia-form
          [existencia]="f.existencia"
          [ubicaciones]="ubicaciones()"
          [unidades]="unidades()"
          [categorias]="categorias()"
          [ubicacionInicial]="ubicacionId()"
          (guardada)="guardada()"
          (cancelar)="formulario.set(null)"
        />
      </app-dialogo>
    }
  `,
  styleUrl: './despensa.scss',
})
export class Despensa implements OnInit {
  private readonly api = inject(DespensaApi);

  protected readonly diasPronto = DIAS_PRONTO;
  protected readonly busqueda = signal('');
  protected readonly ubicacionId = signal<number | null>(null);
  protected readonly soloPronto = signal(false);

  protected readonly existencias = signal<Existencia[]>([]);
  protected readonly ubicaciones = signal<Ubicacion[]>([]);
  protected readonly unidades = signal<Unidad[]>([]);
  protected readonly categorias = signal<Categoria[]>([]);
  protected readonly cargando = signal(true);
  protected readonly error = signal<string | null>(null);
  /** Diálogo abierto: alta (existencia null) o edición. */
  protected readonly formulario = signal<{ existencia: Existencia | null } | null>(null);

  protected readonly caducados = computed(
    () => this.existencias().filter((e) => estadoCaducidad(e.fechaCaducidad) === 'caducado').length,
  );
  protected readonly pronto = computed(
    () =>
      this.existencias().filter((e) =>
        ['hoy', 'pronto'].includes(estadoCaducidad(e.fechaCaducidad) ?? ''),
      ).length,
  );
  protected readonly hayFiltros = computed(
    () => !!this.busqueda().trim() || this.ubicacionId() !== null || this.soloPronto(),
  );
  protected readonly icono = (u: Ubicacion) => iconoUbicacion(u.tipo);

  private readonly filtro = computed(() => ({
    q: this.busqueda().trim() || null,
    ubicacionId: this.ubicacionId(),
    caducaAntesDe: this.soloPronto() ? fechaISO(sumarDias(DIAS_PRONTO)) : null,
  }));

  constructor() {
    toObservable(this.filtro)
      .pipe(
        debounceTime(200),
        tap(() => this.cargando.set(true)),
        switchMap((filtro) =>
          this.api.existencias(filtro).pipe(
            catchError((e) => {
              this.error.set(mensajeDeError(e, 'No se ha podido cargar la despensa.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((existencias) => {
        this.cargando.set(false);
        if (existencias) {
          this.error.set(null);
          this.existencias.set(existencias);
        }
      });
  }

  ngOnInit(): void {
    forkJoin({
      ubicaciones: this.api.ubicaciones(),
      unidades: this.api.unidades(),
      categorias: this.api.categorias(),
    }).subscribe({
      next: ({ ubicaciones, unidades, categorias }) => {
        this.ubicaciones.set(ubicaciones);
        this.unidades.set(unidades);
        this.categorias.set(categorias);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  abrirNueva(): void {
    this.formulario.set({ existencia: null });
  }

  editar(existencia: Existencia): void {
    this.formulario.set({ existencia });
  }

  guardada(): void {
    this.formulario.set(null);
    this.recargar();
  }

  borrar(existencia: Existencia): void {
    if (!confirm(`¿Borrar ${existencia.producto.nombre} de la despensa?`)) {
      return;
    }
    this.api.borrarExistencia(existencia.id).subscribe({
      next: () => this.existencias.update((lista) => lista.filter((e) => e.id !== existencia.id)),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  private recargar(): void {
    this.api.existencias(this.filtro()).subscribe({
      next: (existencias) => this.existencias.set(existencias),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
