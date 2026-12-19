import { Component, computed, input } from '@angular/core';
import { DatePipe } from '@angular/common';
import { diasHasta, estadoCaducidad } from '../core/fechas';

/** Etiqueta con la fecha de caducidad, en rojo si ya pasó y en ámbar si es en los próximos 3 días. */
@Component({
  selector: 'app-caducidad',
  imports: [DatePipe],
  template: `
    @if (fecha(); as f) {
      <span class="etiqueta" [class]="'etiqueta etiqueta-' + estado()">
        @switch (estado()) {
          @case ('caducado') {
            Caducó el {{ f | date: 'd MMM' }}
          }
          @case ('hoy') {
            Caduca hoy
          }
          @case ('pronto') {
            Caduca en {{ dias() }} {{ dias() === 1 ? 'día' : 'días' }}
          }
          @default {
            Caduca el {{ f | date: 'd MMM y' }}
          }
        }
      </span>
    } @else {
      <span class="etiqueta etiqueta-neutra">Sin fecha</span>
    }
  `,
})
export class Caducidad {
  readonly fecha = input<string | null>(null);
  protected readonly estado = computed(() => estadoCaducidad(this.fecha()));
  protected readonly dias = computed(() => {
    const f = this.fecha();
    return f ? diasHasta(f) : 0;
  });
}
