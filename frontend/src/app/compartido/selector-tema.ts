import { Component, inject } from '@angular/core';
import { Tema, TemaService } from '../core/tema.service';

/** Desplegable para elegir tema claro, oscuro o el del sistema. */
@Component({
  selector: 'app-selector-tema',
  template: `
    <label class="selector-tema">
      <span aria-hidden="true">{{
        tema.tema() === 'oscuro' ? '🌙' : tema.tema() === 'claro' ? '☀️' : '🖥️'
      }}</span>
      <span class="solo-lectores">Tema</span>
      <select [value]="tema.tema()" (change)="elegir($event)">
        <option value="sistema">Sistema</option>
        <option value="claro">Claro</option>
        <option value="oscuro">Oscuro</option>
      </select>
    </label>
  `,
  styles: `
    .selector-tema {
      display: inline-flex;
      align-items: center;
      gap: 0.35rem;
    }

    select {
      padding: 0.3rem 0.5rem;
      font-size: 0.875rem;
    }
  `,
})
export class SelectorTema {
  protected readonly tema = inject(TemaService);

  protected elegir(evento: Event): void {
    this.tema.elegir((evento.target as HTMLSelectElement).value as Tema);
  }
}
