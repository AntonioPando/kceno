import { DecimalPipe } from '@angular/common';
import { Component, inject, input, OnInit, output, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CompraApi } from '../core/compra-api';
import { mensajeDeError } from '../core/errores';
import {
  iconoUbicacion,
  ItemLista,
  ListaCompra,
  PasarADespensaRequest,
  Ubicacion,
} from '../core/modelos';

interface Fila {
  item: ItemLista;
  incluir: boolean;
  /** null: la ubicación general. */
  ubicacionId: number | null;
  fechaCaducidad: string;
}

/**
 * Pasa los items comprados a la despensa. Se elige una ubicación general y, si hace falta, otra distinta y la fecha
 * de caducidad de cada producto. Los items que se pasan desaparecen de la lista.
 */
@Component({
  selector: 'app-pasar-a-despensa',
  imports: [FormsModule, DecimalPipe],
  template: `
    <form class="formulario" (ngSubmit)="pasar()">
      @if (error()) {
        <p class="aviso aviso-error" role="alert">{{ error() }}</p>
      }

      <label class="campo">
        <span>Guardar en</span>
        <select name="ubicacionGeneral" [(ngModel)]="ubicacionGeneral">
          <option [ngValue]="null">Sin ubicación</option>
          @for (u of ubicaciones(); track u.id) {
            <option [ngValue]="u.id">{{ icono(u) }} {{ u.nombre }}</option>
          }
        </select>
        <small class="ayuda">Puedes cambiarla para cada producto.</small>
      </label>

      <table class="tabla">
        <thead>
          <tr>
            <th scope="col"><span class="solo-lectores">Pasar</span></th>
            <th scope="col">Producto</th>
            <th scope="col">Ubicación</th>
            <th scope="col">Caduca el</th>
          </tr>
        </thead>
        <tbody>
          @for (f of filas; track f.item.id; let i = $index) {
            <tr [class.desactivada]="!f.incluir">
              <td>
                <input
                  type="checkbox"
                  [name]="'incluir' + i"
                  [(ngModel)]="f.incluir"
                  [attr.aria-label]="'Pasar ' + f.item.nombre"
                />
              </td>
              <td>
                {{ f.item.nombre }}
                <small class="ayuda"
                  >{{ f.item.cantidad ?? 1 | number: '1.0-2' }}
                  {{
                    f.item.unidad?.codigo ?? f.item.producto?.unidadDefecto?.codigo ?? 'ud'
                  }}</small
                >
              </td>
              <td>
                <select
                  [name]="'ubicacion' + i"
                  [(ngModel)]="f.ubicacionId"
                  [disabled]="!f.incluir"
                  [attr.aria-label]="'Ubicación de ' + f.item.nombre"
                >
                  <option [ngValue]="null">Como la general</option>
                  @for (u of ubicaciones(); track u.id) {
                    <option [ngValue]="u.id">{{ icono(u) }} {{ u.nombre }}</option>
                  }
                </select>
              </td>
              <td>
                <input
                  type="date"
                  [name]="'caducidad' + i"
                  [(ngModel)]="f.fechaCaducidad"
                  [disabled]="!f.incluir"
                  [attr.aria-label]="'Caducidad de ' + f.item.nombre"
                />
              </td>
            </tr>
          }
        </tbody>
      </table>

      <div class="acciones">
        <button type="button" class="boton boton-secundario" (click)="cancelar.emit()">
          Cancelar
        </button>
        <button type="submit" class="boton" [disabled]="enviando() || seleccionados() === 0">
          {{ enviando() ? 'Pasando…' : 'Pasar ' + seleccionados() + ' a la despensa' }}
        </button>
      </div>
    </form>
  `,
})
export class PasarADespensa implements OnInit {
  private readonly api = inject(CompraApi);

  readonly lista = input.required<ListaCompra>();
  readonly items = input.required<ItemLista[]>();
  readonly ubicaciones = input<Ubicacion[]>([]);

  readonly hecho = output<{ lista: ListaCompra; total: number }>();
  readonly cancelar = output<void>();

  protected filas: Fila[] = [];
  protected ubicacionGeneral: number | null = null;
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);
  protected readonly icono = (u: Ubicacion) => iconoUbicacion(u.tipo);

  ngOnInit(): void {
    this.filas = this.items().map((item) => ({
      item,
      incluir: true,
      ubicacionId: null,
      fechaCaducidad: '',
    }));
    const despensa = this.ubicaciones().find((u) => u.tipo === 'DESPENSA') ?? this.ubicaciones()[0];
    this.ubicacionGeneral = despensa?.id ?? null;
  }

  seleccionados(): number {
    return this.filas.filter((f) => f.incluir).length;
  }

  pasar(): void {
    const elegidas = this.filas.filter((f) => f.incluir);
    if (elegidas.length === 0) {
      return;
    }
    const datos: PasarADespensaRequest = {
      ubicacionId: this.ubicacionGeneral,
      items: elegidas.map((f) => ({
        itemId: f.item.id,
        ubicacionId: f.ubicacionId,
        fechaCaducidad: f.fechaCaducidad || null,
      })),
    };
    this.enviando.set(true);
    this.error.set(null);
    this.api.pasarADespensa(this.lista().id, datos).subscribe({
      next: (r) => this.hecho.emit({ lista: r.lista, total: r.existencias.length }),
      error: (e) => {
        this.enviando.set(false);
        this.error.set(mensajeDeError(e));
      },
    });
  }
}
