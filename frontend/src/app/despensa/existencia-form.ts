import { Component, DestroyRef, inject, input, OnInit, output, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { catchError, debounceTime, distinctUntilChanged, of, switchMap } from 'rxjs';
import { DespensaApi } from '../core/despensa-api';
import { mensajeDeError } from '../core/errores';
import { fechaISO } from '../core/fechas';
import {
  Categoria,
  Existencia,
  ExistenciaRequest,
  iconoUbicacion,
  Producto,
  Ubicacion,
  Unidad,
} from '../core/modelos';

/**
 * Alta y edición de un alimento. El producto se escribe a mano con sugerencias del catálogo: si coincide con uno
 * existente se usa ese y, si no, el backend crea un producto propio con ese nombre.
 */
@Component({
  selector: 'app-existencia-form',
  imports: [ReactiveFormsModule],
  template: `
    <form class="formulario" [formGroup]="form" (ngSubmit)="guardar()" novalidate>
      @if (error()) {
        <p class="aviso aviso-error" role="alert">{{ error() }}</p>
      }

      <label class="campo">
        <span>Alimento</span>
        <input
          type="text"
          formControlName="producto"
          list="sugerencias-producto"
          placeholder="Leche, huevos, arroz…"
          maxlength="150"
          autocomplete="off"
          required
        />
        <datalist id="sugerencias-producto">
          @for (p of sugerencias(); track p.id) {
            <option [value]="p.nombre"></option>
          }
        </datalist>
        @if (form.controls.producto.touched && form.controls.producto.invalid) {
          <small class="error-campo">Escribe qué alimento es</small>
        } @else if (productoElegido(); as p) {
          <small class="ayuda"
            >{{ p.propio ? 'Producto tuyo' : 'Del catálogo'
            }}{{ p.categoria ? ' · ' + p.categoria.nombre : '' }}</small
          >
        } @else if (form.controls.producto.value.trim()) {
          <small class="ayuda">Producto nuevo: se guardará con este nombre</small>
        }
      </label>

      @if (!productoElegido()) {
        <label class="campo">
          <span>Categoría <em>(opcional)</em></span>
          <select formControlName="categoriaId">
            <option [ngValue]="null">Sin categoría</option>
            @for (c of categorias(); track c.id) {
              <option [ngValue]="c.id">{{ c.icono ? c.icono + ' ' : '' }}{{ c.nombre }}</option>
            }
          </select>
        </label>
      }

      <div class="fila-campos">
        <label class="campo">
          <span>Cantidad</span>
          <input type="number" formControlName="cantidad" min="0" step="any" required />
          @if (form.controls.cantidad.touched && form.controls.cantidad.invalid) {
            <small class="error-campo">Un número de 0 en adelante</small>
          }
        </label>
        <label class="campo">
          <span>Unidad</span>
          <select formControlName="unidadId" required>
            @for (u of unidades(); track u.id) {
              <option [ngValue]="u.id">{{ u.nombre }} ({{ u.codigo }})</option>
            }
          </select>
        </label>
      </div>

      <label class="campo">
        <span>Ubicación</span>
        <select formControlName="ubicacionId">
          <option [ngValue]="null">Sin ubicación</option>
          @for (u of ubicaciones(); track u.id) {
            <option [ngValue]="u.id">{{ icono(u) }} {{ u.nombre }}</option>
          }
        </select>
      </label>

      <div class="fila-campos">
        <label class="campo">
          <span>Caduca el <em>(opcional)</em></span>
          <input type="date" formControlName="fechaCaducidad" />
        </label>
        <label class="campo">
          <span>Comprado el <em>(opcional)</em></span>
          <input type="date" formControlName="fechaCompra" />
        </label>
      </div>

      <label class="campo-check">
        <input type="checkbox" formControlName="abierto" />
        <span>Está abierto</span>
      </label>

      <label class="campo">
        <span>Notas <em>(opcional)</em></span>
        <input type="text" formControlName="notas" maxlength="255" />
      </label>

      <div class="acciones">
        <button type="button" class="boton boton-secundario" (click)="cancelar.emit()">
          Cancelar
        </button>
        <button type="submit" class="boton" [disabled]="enviando()">
          {{
            enviando() ? 'Guardando…' : existencia() ? 'Guardar cambios' : 'Añadir a la despensa'
          }}
        </button>
      </div>
    </form>
  `,
})
export class ExistenciaForm implements OnInit {
  private readonly api = inject(DespensaApi);
  private readonly destroyRef = inject(DestroyRef);

  readonly existencia = input<Existencia | null>(null);
  readonly ubicaciones = input<Ubicacion[]>([]);
  readonly unidades = input<Unidad[]>([]);
  readonly categorias = input<Categoria[]>([]);
  /** Ubicación que se propone al añadir (la del filtro activo, si hay). */
  readonly ubicacionInicial = input<number | null>(null);

  readonly guardada = output<Existencia>();
  readonly cancelar = output<void>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    producto: ['', [Validators.required, Validators.maxLength(150)]],
    categoriaId: new FormControl<number | null>(null),
    cantidad: [1, [Validators.required, Validators.min(0)]],
    unidadId: new FormControl<number | null>(null, Validators.required),
    ubicacionId: new FormControl<number | null>(null),
    fechaCaducidad: [''],
    fechaCompra: [''],
    abierto: [false],
    notas: ['', Validators.maxLength(255)],
  });

  protected readonly sugerencias = signal<Producto[]>([]);
  protected readonly productoElegido = signal<Producto | null>(null);
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly icono = (u: Ubicacion) => iconoUbicacion(u.tipo);

  ngOnInit(): void {
    const e = this.existencia();
    if (e) {
      this.sugerencias.set([e.producto]);
      this.productoElegido.set(e.producto);
      this.form.setValue({
        producto: e.producto.nombre,
        categoriaId: e.producto.categoria?.id ?? null,
        cantidad: e.cantidad,
        unidadId: e.unidad.id,
        ubicacionId: e.ubicacion?.id ?? null,
        fechaCaducidad: e.fechaCaducidad ?? '',
        fechaCompra: e.fechaCompra ?? '',
        abierto: e.abierto,
        notas: e.notas ?? '',
      });
    } else {
      const ud = this.unidades().find((u) => u.codigo === 'ud') ?? this.unidades()[0];
      this.form.patchValue({
        unidadId: ud?.id ?? null,
        ubicacionId: this.ubicacionInicial(),
        fechaCompra: fechaISO(),
      });
    }

    this.form.controls.producto.valueChanges
      .pipe(
        debounceTime(250),
        distinctUntilChanged(),
        switchMap((texto) => {
          this.resolverProducto(texto, this.sugerencias());
          return texto.trim().length < 2
            ? of([] as Producto[])
            : this.api.productos(texto).pipe(catchError(() => of([] as Producto[])));
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe((productos) => {
        this.sugerencias.set(productos);
        this.resolverProducto(this.form.controls.producto.value, productos);
      });
  }

  guardar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    const producto = this.productoElegido();
    const datos: ExistenciaRequest = {
      productoId: producto?.id ?? null,
      nombreProducto: producto ? null : v.producto.trim(),
      categoriaId: producto ? null : v.categoriaId,
      cantidad: Number(v.cantidad),
      unidadId: v.unidadId,
      ubicacionId: v.ubicacionId,
      fechaCaducidad: v.fechaCaducidad || null,
      fechaCompra: v.fechaCompra || null,
      abierto: v.abierto,
      notas: v.notas.trim() || null,
    };
    const actual = this.existencia();
    const peticion = actual
      ? this.api.actualizarExistencia(actual.id, datos)
      : this.api.crearExistencia(datos);
    this.enviando.set(true);
    this.error.set(null);
    peticion.subscribe({
      next: (guardada) => this.guardada.emit(guardada),
      error: (e) => {
        this.enviando.set(false);
        this.error.set(mensajeDeError(e));
      },
    });
  }

  /** Si el nombre escrito es el de un producto conocido, se usa ese producto y su unidad por defecto. */
  private resolverProducto(texto: string, candidatos: Producto[]): void {
    const nombre = texto.trim().toLocaleLowerCase('es');
    const encontrado = candidatos.find((p) => p.nombre.toLocaleLowerCase('es') === nombre) ?? null;
    const anterior = this.productoElegido();
    this.productoElegido.set(encontrado);
    if (
      encontrado &&
      encontrado.id !== anterior?.id &&
      encontrado.unidadDefecto &&
      !this.existencia()
    ) {
      this.form.controls.unidadId.setValue(encontrado.unidadDefecto.id);
    }
  }
}
