import { Component, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { erroresDeCampo, mensajeDeError } from '../core/errores';
import { SesionService } from '../core/sesion.service';

@Component({
  selector: 'app-registro',
  imports: [ReactiveFormsModule, RouterLink],
  template: `
    <div class="pagina-auth">
      <form class="tarjeta tarjeta-auth" [formGroup]="form" (ngSubmit)="registrar()" novalidate>
        <h1>🥕 Kceno</h1>
        <p class="subtitulo">Crea tu cuenta para organizar la despensa</p>

        @if (error()) {
          <p class="aviso aviso-error" role="alert">{{ error() }}</p>
        }

        <label class="campo">
          <span>Nombre</span>
          <input
            type="text"
            formControlName="nombre"
            autocomplete="given-name"
            maxlength="100"
            required
          />
          @if (form.controls.nombre.touched && form.controls.nombre.invalid) {
            <small class="error-campo">Escribe tu nombre</small>
          }
        </label>

        <label class="campo">
          <span>Email</span>
          <input
            type="email"
            formControlName="email"
            autocomplete="email"
            maxlength="255"
            required
          />
          @if (form.controls.email.touched && form.controls.email.invalid) {
            <small class="error-campo">Escribe un email válido</small>
          }
        </label>

        <label class="campo">
          <span>Contraseña</span>
          <input
            type="password"
            formControlName="password"
            autocomplete="new-password"
            maxlength="72"
            required
          />
          @if (form.controls.password.touched && form.controls.password.invalid) {
            <small class="error-campo">Entre 8 y 72 caracteres</small>
          } @else {
            <small class="ayuda">Al menos 8 caracteres</small>
          }
        </label>

        <button type="submit" class="boton boton-ancho" [disabled]="enviando()">
          {{ enviando() ? 'Creando cuenta…' : 'Crear cuenta' }}
        </button>

        <p class="pie-auth">¿Ya tienes cuenta? <a routerLink="/login">Inicia sesión</a></p>
      </form>
    </div>
  `,
})
export class Registro {
  private readonly sesion = inject(SesionService);
  private readonly router = inject(Router);

  protected readonly form = inject(NonNullableFormBuilder).group({
    nombre: ['', [Validators.required, Validators.maxLength(100)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(255)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });
  protected readonly enviando = signal(false);
  protected readonly error = signal<string | null>(null);

  registrar(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const { nombre, email, password } = this.form.getRawValue();
    this.enviando.set(true);
    this.error.set(null);
    this.sesion.registro(nombre.trim(), email.trim(), password).subscribe({
      next: () => this.router.navigate(['/despensa']),
      error: (e) => {
        this.enviando.set(false);
        const campos = erroresDeCampo(e);
        for (const [campo, mensaje] of Object.entries(campos)) {
          this.form.get(campo)?.setErrors({ servidor: mensaje });
        }
        this.error.set(mensajeDeError(e));
      },
    });
  }
}
