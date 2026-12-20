import { Injectable, signal } from '@angular/core';

/** `sistema` sigue el modo claro u oscuro del sistema operativo o del navegador. */
export type Tema = 'claro' | 'oscuro' | 'sistema';

export const CLAVE_TEMA = 'kceno.tema';

/**
 * Guarda el tema que elige el usuario (localStorage) y lo aplica como atributo `data-tema` en
 * `<html>`. Con `sistema` se quita el atributo y los estilos siguen `prefers-color-scheme`.
 * El script de `index.html` aplica el tema guardado antes de arrancar Angular para que la página
 * no parpadee en claro al recargar.
 */
@Injectable({ providedIn: 'root' })
export class TemaService {
  readonly tema = signal<Tema>(leerGuardado());

  constructor() {
    aplicar(this.tema());
  }

  elegir(tema: Tema): void {
    if (tema === 'sistema') {
      localStorage.removeItem(CLAVE_TEMA);
    } else {
      localStorage.setItem(CLAVE_TEMA, tema);
    }
    this.tema.set(tema);
    aplicar(tema);
  }
}

function aplicar(tema: Tema): void {
  const raiz = document.documentElement;
  if (tema === 'sistema') {
    raiz.removeAttribute('data-tema');
  } else {
    raiz.setAttribute('data-tema', tema);
  }
}

function leerGuardado(): Tema {
  try {
    const guardado = localStorage.getItem(CLAVE_TEMA);
    return guardado === 'claro' || guardado === 'oscuro' ? guardado : 'sistema';
  } catch {
    return 'sistema';
  }
}
