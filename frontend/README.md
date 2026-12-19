# Front de Kceno

Aplicación Angular 22 (componentes standalone, signals y sin zone.js) que consume la API del [backend](../backend/README.md).

## Arrancar en local

Con el backend ya arrancado en `http://localhost:8080`:

```bash
cd frontend
npm install
npm start            # http://localhost:4200
```

La URL de la API está en `src/environments/environment.ts`. El backend ya permite CORS desde `http://localhost:4200` (`KCENO_CORS_ORIGENES`).

## Comandos

| Comando | Qué hace |
| --- | --- |
| `npm start` | Servidor de desarrollo con recarga en caliente |
| `npm run build` | Compilación de producción en `dist/frontend` |
| `npm test -- --watch=false` | Pruebas unitarias con Vitest |

## Pantallas

| Ruta | Qué hay |
| --- | --- |
| `/registro`, `/login` | Crear cuenta e iniciar sesión |
| `/despensa` | Los alimentos que hay en casa: buscar, filtrar por ubicación o por los que caducan en 7 días, añadir, editar y borrar. Avisa de lo caducado y de lo que caduca en 3 días o menos |
| `/ubicaciones` | Despensa, nevera, congelador y las que crees tú |
| `/listas` | Listas de la compra por estado (activas, completadas, archivadas) |
| `/listas/:id` | Añadir productos, marcarlos como comprados y pasar lo comprado a la despensa eligiendo ubicación y fecha de caducidad de cada uno |

## Cómo está organizado

```
src/app/
  core/          API (despensa-api, compra-api), sesión JWT, interceptor, guards, modelos y utilidades
  compartido/    Componentes reutilizables (diálogo, etiqueta de caducidad)
  auth/          Login y registro
  layout/        Cabecera y navegación de la zona privada
  despensa/      Existencias
  ubicaciones/   Ubicaciones
  compras/       Listas de la compra y paso a la despensa
```

## Sesión

El login y el registro devuelven un JWT que se guarda en `localStorage` junto con su fecha de caducidad (`expiraEn`). El interceptor `authInterceptor` lo envía como `Authorization: Bearer <token>` en cada petición a la API. Si el token ha caducado o la API responde `401`, la sesión se cierra y se vuelve al login, que después lleva a la pantalla donde estaba el usuario.
