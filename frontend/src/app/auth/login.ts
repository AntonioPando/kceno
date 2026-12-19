import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { mensajeDeError } from '../core/errores';
import { SesionService } from '../core/sesion.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="pagina-auth">
      <form class="tarjeta tarjeta-auth" [formGroup]="form" (ngSubmit)="entrar()" novalidate>
        <h1>🥕 Kceno</h1>
        <p class="subtitulo">Inicia sesión para ver tu despensa</p>

        @if (caducada()) {
          <p class="aviso aviso-info">Tu sesión ha caducado. Vuelve a iniciarla.</p>
        }
        @if (error()) {
          <p class="aviso aviso-error" role="alert">{{ error() }}</p>
        }

        <label class="campo">
          <span>Email</span>
          <input type="email" formControlName="email" autocomplete="email" required />
          @if (form.controls.email.touched && form.controls.email.invalid) {
            <small class="error-campo">Escribe un email válido</small>
          }
        </label>

        <label class="campo">
          <span>Contraseña</span>
          <input
            type="password"
            formControlName="password"
            autocomplete="current-password"
            required
          />
          @if (form.controls.password.touched && form.controls.password.invalid) {
            <small class="error-campo">Escribe tu contraseña</small>
          }
        </label>

        <button type="submit" class="boton boton-ancho" [disabled]="enviando()">
          {{ enviando() ? 'Entrando…' : 'Entrar' }}
        </button>

        <p class="pie-auth">¿No tienes cuenta? <a routerLink="/registro">Crea una</a></p>
      </form>
    </div>
  `,
})
export class Login {
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  /** Parámetros de la URL que pone el guard o el interceptor. */
  readonly volver = input<string>();
  readonly caducada = input<string>();

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);

  entrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { email, password } = this.form.getRawValue();
    this.enviando.set(true);
    this.error.set(null);
    this.sesion.login(email.trim(), password).subscribe({
      next: () => this.router.navigateByUrl(destinoSeguro(this.volver())),
      error: (e) => {
        this.enviando.set(false);
        this.error.set(mensajeDeError(e));
      },
    });
  }
}

/** Solo rutas internas, para que `volver` no pueda sacar al usuario a otra web. */
export function destinoSeguro(volver: string | undefined): string {
  return volver &&
    volver.startsWith('/') &&
    !volver.startsWith('//') &&
    !volver.startsWith('/login')
    ? volver
    : '/despensa';
}
