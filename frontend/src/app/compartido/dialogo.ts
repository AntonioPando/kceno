import { Component, input, output } from '@angular/core';

/** Ventana modal sencilla. Se cierra con Escape, con la ✕ o desde el contenido emitiendo `cerrar`. */
@Component({
  selector: 'app-dialogo',
  template: `
    <div class="fondo-dialogo">
      <section class="dialogo" role="dialog" aria-modal="true" [attr.aria-label]="titulo()">
        <header class="dialogo-cabecera">
          <h2>{{ titulo() }}</h2>
          <button type="button" class="boton-icono" aria-label="Cerrar" (click)="cerrar.emit()">
            ✕
          </button>
        </header>
        <ng-content />
      </section>
    </div>
  `,
  host: { '(document:keydown.escape)': 'cerrar.emit()' },
})
export class Dialogo {
  readonly titulo = input.required<string>();
  readonly cerrar = output<void>();
}
