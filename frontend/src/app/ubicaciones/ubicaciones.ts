import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DespensaApi } from '../core/despensa-api';
import { mensajeDeError } from '../core/errores';
import { iconoUbicacion, TipoUbicacion, TIPOS_UBICACION, Ubicacion } from '../core/modelos';

interface Borrador {
  nombre: string;
  tipo: TipoUbicacion;
}

/** Sitios de casa donde se guardan los alimentos: despensa, nevera, congelador… */
@Component({
  selector: 'app-ubicaciones',
  imports: [FormsModule],
  template: `
    <div class="cabecera-pagina">
      <div>
        <h1>Ubicaciones</h1>
        <p class="subtitulo">Los sitios de casa donde guardas los alimentos.</p>
      </div>
    </div>

    <form class="tarjeta formulario-linea" (ngSubmit)="crear()">
      <input
        type="text"
        name="nombre"
        placeholder="Nueva ubicación, p. ej. Armario de la cocina"
        aria-label="Nombre de la nueva ubicación"
        maxlength="80"
        [(ngModel)]="nueva.nombre"
      />
      <select name="tipo" aria-label="Tipo" [(ngModel)]="nueva.tipo">
        @for (t of tipos; track t.valor) {
          <option [value]="t.valor">{{ t.icono }} {{ t.nombre }}</option>
        }
      </select>
      <button type="submit" class="boton" [disabled]="!nueva.nombre.trim()">Añadir</button>
    </form>

    @if (error()) {
      <p class="aviso aviso-error" role="alert">{{ error() }}</p>
    }

    <ul class="lista-tarjetas">
      @for (u of ubicaciones(); track u.id) {
        <li class="tarjeta fila-simple">
          @if (editando() === u.id) {
            <form class="formulario-linea" (ngSubmit)="guardar(u)">
              <input
                type="text"
                name="nombre"
                aria-label="Nombre"
                maxlength="80"
                [(ngModel)]="borrador.nombre"
              />
              <select name="tipo" aria-label="Tipo" [(ngModel)]="borrador.tipo">
                @for (t of tipos; track t.valor) {
                  <option [value]="t.valor">{{ t.icono }} {{ t.nombre }}</option>
                }
              </select>
              <button type="submit" class="boton boton-peque" [disabled]="!borrador.nombre.trim()">
                Guardar
              </button>
              <button
                type="button"
                class="boton boton-secundario boton-peque"
                (click)="editando.set(null)"
              >
                Cancelar
              </button>
            </form>
          } @else {
            <span class="nombre-fila">{{ icono(u.tipo) }} {{ u.nombre }}</span>
            <span class="etiqueta etiqueta-neutra">{{ nombreTipo(u.tipo) }}</span>
            <span class="relleno"></span>
            <button type="button" class="boton boton-secundario boton-peque" (click)="editar(u)">
              Editar
            </button>
            <button type="button" class="boton boton-peligro boton-peque" (click)="borrar(u)">
              Borrar
            </button>
          }
        </li>
      } @empty {
        <li class="vacio">Aún no tienes ubicaciones.</li>
      }
    </ul>
  `,
})
export class Ubicaciones implements OnInit {
  private readonly api = inject(DespensaApi);

  protected readonly tipos = TIPOS_UBICACION;
  protected readonly ubicaciones = signal<Ubicacion[]>([]);
  protected readonly editando = signal<number | null>(null);
  protected readonly error = signal<string | null>(null);
  protected nueva: Borrador = { nombre: '', tipo: 'DESPENSA' };
  protected borrador: Borrador = { nombre: '', tipo: 'DESPENSA' };
  protected readonly icono = iconoUbicacion;

  ngOnInit(): void {
    this.api.ubicaciones().subscribe({
      next: (u) => this.ubicaciones.set(u),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  nombreTipo(tipo: TipoUbicacion): string {
    return TIPOS_UBICACION.find((t) => t.valor === tipo)?.nombre ?? tipo;
  }

  crear(): void {
    const nombre = this.nueva.nombre.trim();
    if (!nombre) {
      return;
    }
    this.api.crearUbicacion(nombre, this.nueva.tipo).subscribe({
      next: (creada) => {
        this.ubicaciones.update((lista) => [...lista, creada]);
        this.nueva = { nombre: '', tipo: this.nueva.tipo };
        this.error.set(null);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  editar(u: Ubicacion): void {
    this.borrador = { nombre: u.nombre, tipo: u.tipo };
    this.editando.set(u.id);
  }

  guardar(u: Ubicacion): void {
    const nombre = this.borrador.nombre.trim();
    if (!nombre) {
      return;
    }
    this.api.actualizarUbicacion(u.id, nombre, this.borrador.tipo).subscribe({
      next: (actualizada) => {
        this.ubicaciones.update((lista) => lista.map((x) => (x.id === u.id ? actualizada : x)));
        this.editando.set(null);
        this.error.set(null);
      },
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }

  borrar(u: Ubicacion): void {
    if (
      !confirm(
        `¿Borrar la ubicación ${u.nombre}? Los alimentos que tenga se quedarán sin ubicación.`,
      )
    ) {
      return;
    }
    this.api.borrarUbicacion(u.id).subscribe({
      next: () => this.ubicaciones.update((lista) => lista.filter((x) => x.id !== u.id)),
      error: (e) => this.error.set(mensajeDeError(e)),
    });
  }
}
