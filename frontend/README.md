# Front de Kceno

Aplicación Angular 22 (componentes standalone, signals y sin zone.js) que consume la API del [backend](../backend/README.md).

## Arrancar en local

Con el backend ya arrancado en `http://localhost:8080`:

```bash
cd frontend
npm install
npm start            # http://localhost:4200
```

La URL de la API está en `src/environments/environment.ts`. El backend ya permite CORS desde `http://localhost:4200` y desde la app Android (`KCENO_CORS_ORIGENES`).

## Comandos

| Comando | Qué hace |
| --- | --- |
| `npm start` | Servidor de desarrollo con recarga en caliente |
| `npm run build` | Compilación de producción en `dist/frontend` |
| `npm test -- --watch=false` | Pruebas unitarias con Vitest |
| `npm run android` | Compila para Android, copia el resultado a `android/` y abre Android Studio |

## App Android

La misma app se empaqueta para Android con [Capacitor](https://capacitorjs.com). La web no cambia: `npm start` y `npm run build` siguen igual, y la carpeta `android/` es un proyecto de Android Studio que envuelve el resultado de `npm run build:android`.

### Probar en tu móvil con el backend en tu PC

1. **IP del PC.** En Windows, `ipconfig` y apunta la "Dirección IPv4" de tu wifi (algo como `192.168.1.35`). Ponla en `src/environments/environment.android.ts`.
2. **Backend.** Arráncalo como siempre (`./mvnw spring-boot:run`). La primera vez Windows puede preguntar por el firewall para Java: permite las redes privadas. Comprueba desde el navegador del móvil que abre `http://TU-IP:8080/api/ubicaciones` (debe dar un `401`, eso es que llega).
3. **Móvil.** Ajustes → Información del teléfono → pulsa 7 veces en "Número de compilación" para activar las opciones de desarrollador, y dentro activa "Depuración USB". Conéctalo al PC por USB y acepta el aviso.
4. **App.** `npm run android`. Se abre Android Studio; espera a que termine de sincronizar Gradle, elige tu móvil arriba y pulsa ▶ Run.

El móvil y el PC tienen que estar en la misma wifi. Cada vez que cambies el front, vuelve a lanzar `npm run android` (o `npm run build:android && npx cap sync android` con Android Studio ya abierto) y pulsa Run otra vez.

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
