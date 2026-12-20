import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { SelectorTema } from '../compartido/selector-tema';
import { SesionService } from '../core/sesion.service';

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, SelectorTema],
  template: `
    <header class="cabecera">
      <a class="marca" routerLink="/despensa">🥕 Kceno</a>
      <nav class="menu" aria-label="Secciones">
        <a routerLink="/despensa" routerLinkActive="activo">Despensa</a>
        <a routerLink="/listas" routerLinkActive="activo">Listas de la compra</a>
        <a routerLink="/ubicaciones" routerLinkActive="activo">Ubicaciones</a>
      </nav>
      <div class="usuario">
        <app-selector-tema />
        <span class="nombre">{{ sesion.usuario()?.nombre }}</span>
        <button type="button" class="boton boton-secundario boton-peque" (click)="salir()">
          Salir
        </button>
      </div>
    </header>
    <main class="contenido">
      <router-outlet />
    </main>
  `,
  styleUrl: './layout.scss',
})
export class Layout {
  protected readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  salir(): void {
    this.sesion.cerrar();
    this.router.navigate(['/login']);
  }
}
