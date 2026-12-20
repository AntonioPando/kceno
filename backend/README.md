# Backend de Kceno

API REST en Java 21 y Spring Boot 4 sobre MySQL 8.

## Arrancar en local

```bash
cd backend
docker compose up -d          # MySQL 8.4 en localhost:3306 (base de datos, usuario y contraseña: kceno)
./mvnw spring-boot:run        # API en http://localhost:8080
```

Al arrancar, Flyway crea las tablas con `src/main/resources/db/migration/V1__esquema_inicial.sql` e Hibernate comprueba que las entidades coinciden con ellas (`ddl-auto: validate`). Cualquier cambio de esquema va en una migración nueva (`V2__...sql`), nunca editando la V1.

## Configuración

| Variable | Por defecto | Para qué |
| --- | --- | --- |
| `KCENO_DB_URL` | `jdbc:mysql://localhost:3306/kceno` | Conexión a MySQL |
| `KCENO_DB_USER` / `KCENO_DB_PASSWORD` | `kceno` / `kceno` | Credenciales de MySQL |
| `KCENO_JWT_SECRET` | clave de desarrollo | Clave HMAC de los tokens, mínimo 32 caracteres. Cámbiala fuera de local |
| `KCENO_JWT_DURACION` | `24h` | Validez de un token |
| `KCENO_CORS_ORIGENES` | `http://localhost:4200,https://localhost` | Orígenes del front de Angular y de la app Android, separados por comas |

## Autenticación

La API no guarda sesión. El registro y el login devuelven un JWT que el front envía en cada petición con la cabecera `Authorization: Bearer <token>`. Las contraseñas se guardan con BCrypt.

| Método | Ruta | Acceso | Qué hace |
| --- | --- | --- | --- |
| `POST` | `/api/auth/registro` | Público | Crea la cuenta (`email`, `password` de 8 a 72 caracteres, `nombre`) y devuelve el token. `409` si el email ya existe |
| `POST` | `/api/auth/login` | Público | Devuelve un token nuevo. `401` si el email o la contraseña no son correctos |
| `GET` | `/api/usuarios/me` | Con token | Datos del usuario que ha iniciado sesión |

Ejemplo de respuesta de registro o login:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "expiraEn": "2026-12-20T02:00:00Z",
  "usuario": { "id": 1, "email": "antonio@example.com", "nombre": "Antonio", "createdAt": "2026-12-19T02:00:00" }
}
```

Los errores siguen el formato `application/problem+json`. Los de validación incluyen `errores` con el mensaje de cada campo.

## Despensa

Todas las rutas necesitan token y solo ven o cambian los datos del usuario que ha iniciado sesión. Pedir un id de otro usuario devuelve `404`, igual que uno que no existe.

### Catálogos

| Método | Ruta | Qué hace |
| --- | --- | --- |
| `GET` | `/api/unidades` | Unidades de medida (`g`, `kg`, `ml`, `l`, `ud`, `paq`) |
| `GET` | `/api/categorias` | Categorías de alimentos |
| `GET` | `/api/productos?q=leche` | Productos del catálogo común y propios del usuario (`propio: true`), filtrados por nombre. Máximo 50 |

### Ubicaciones

Al registrarse, cada usuario recibe Despensa, Nevera y Congelador. Los tipos son `DESPENSA`, `NEVERA`, `CONGELADOR` y `OTRO`.

| Método | Ruta | Qué hace |
| --- | --- | --- |
| `GET` | `/api/ubicaciones` | Lista sus ubicaciones |
| `POST` | `/api/ubicaciones` | Crea una (`nombre`, `tipo`). `409` si ya tiene una con ese nombre |
| `PUT` | `/api/ubicaciones/{id}` | Cambia nombre y tipo |
| `DELETE` | `/api/ubicaciones/{id}` | La borra. Sus existencias se quedan sin ubicación |

### Existencias

| Método | Ruta | Qué hace |
| --- | --- | --- |
| `GET` | `/api/existencias` | Lista sus alimentos, los que caducan antes primero y los que no tienen fecha al final. Filtros opcionales: `ubicacionId`, `tipoUbicacion`, `caducaAntesDe` (`AAAA-MM-DD`, incluido) y `q` (nombre del producto) |
| `GET` | `/api/existencias/{id}` | Un alimento |
| `POST` | `/api/existencias` | Añade un alimento. Devuelve `201` |
| `PUT` | `/api/existencias/{id}` | Lo reemplaza entero con los datos enviados |
| `DELETE` | `/api/existencias/{id}` | Lo borra. Devuelve `204` |

Cuerpo de `POST` y `PUT`:

```json
{
  "nombreProducto": "Leche entera",
  "cantidad": 2,
  "unidadId": 4,
  "ubicacionId": 2,
  "fechaCaducidad": "2027-01-10",
  "fechaCompra": "2026-12-19",
  "abierto": false,
  "notas": "La de oferta"
}
```

- El producto va en `productoId` o en `nombreProducto`, uno de los dos. Con el nombre se busca, sin distinguir mayúsculas, entre sus productos y los del catálogo común; si no existe se crea como producto propio, en la categoría `categoriaId` si se indica.
- `cantidad` es obligatoria y no puede ser negativa (hasta 2 decimales).
- Sin `unidadId` se usa la unidad por defecto del producto; si no la tiene, `400`.
- `ubicacionId`, las fechas, `abierto` (por defecto `false`) y `notas` son opcionales.

La respuesta incluye el producto (con su categoría), la unidad y la ubicación completas, además de `createdAt` y `updatedAt`.

## Lista de la compra

Igual que la despensa, todas las rutas necesitan token y solo ven o cambian las listas del usuario. Un id de otro usuario, o un item que no es de esa lista, devuelve `404`.

### Listas

Los estados son `ACTIVA`, `COMPLETADA` y `ARCHIVADA`.

| Método | Ruta | Qué hace |
| --- | --- | --- |
| `GET` | `/api/listas-compra` | Sus listas con sus items, las más recientes primero. Filtro opcional: `estado` |
| `GET` | `/api/listas-compra/{id}` | Una lista con sus items |
| `POST` | `/api/listas-compra` | Crea una (`nombre`). Devuelve `201` |
| `PUT` | `/api/listas-compra/{id}` | Cambia el `nombre` y, si se envía, el `estado`. Al pasar a `COMPLETADA` se rellena `completadaAt` |
| `DELETE` | `/api/listas-compra/{id}` | La borra con todos sus items. Devuelve `204` |

En la respuesta, `items` lleva primero lo que falta por comprar y después lo comprado, y `totalItems` e `itemsComprados` sirven para mostrar el progreso.

### Items

| Método | Ruta | Qué hace |
| --- | --- | --- |
| `POST` | `/api/listas-compra/{id}/items` | Añade un item. Devuelve `201` |
| `PUT` | `/api/listas-compra/{id}/items/{itemId}` | Lo reemplaza con los datos enviados |
| `PUT` | `/api/listas-compra/{id}/items/{itemId}/comprado` | Lo marca o desmarca como comprado: `{"comprado": true}` |
| `DELETE` | `/api/listas-compra/{id}/items/{itemId}` | Lo quita de la lista. Devuelve `204` |

Cuerpo de `POST` y `PUT`:

```json
{ "nombre": "Leche", "productoId": null, "cantidad": 6, "unidadId": 4, "comprado": false }
```

- Hace falta `productoId` o `nombre`. Con el producto, el nombre por defecto es el suyo. Con solo el nombre, el item se enlaza al producto que el usuario ya ve con ese nombre (suyo o del catálogo común), si lo hay; si no, se queda como texto libre.
- `cantidad` (mayor que cero) y `unidadId` son opcionales. Sin unidad se usa la del producto, si tiene.
- `comprado` solo se tiene en cuenta en el `PUT`; si falta, no cambia.

### Pasar lo comprado a la despensa

`POST /api/listas-compra/{id}/pasar-a-despensa` crea una existencia por cada item comprado y lo quita de la lista. El cuerpo es opcional:

```json
{
  "ubicacionId": 1,
  "items": [
    { "itemId": 7, "ubicacionId": 2, "fechaCaducidad": "2027-01-15" },
    { "itemId": 8 }
  ]
}
```

- Sin `items` pasan todos los marcados como comprados. Si se indican, todos tienen que estar comprados (`400` si no). Si no hay nada comprado, `400`.
- `ubicacionId` es la ubicación por defecto y cada item puede llevar la suya y su `fechaCaducidad`. Sin ubicación, la existencia queda sin ubicación.
- La fecha de compra es la de hoy. Un item sin cantidad entra como 1, y uno sin unidad usa la de su producto o, si no tiene, unidades (`ud`).
- Si ya tienes en la despensa ese producto, en la misma unidad y sin abrir, la cantidad se suma a esa existencia (y su fecha de compra pasa a ser hoy) en lugar de crear otra línea. Solo restringen la búsqueda la ubicación y la caducidad indicadas en el propio item: la `ubicacionId` general es para lo que entra nuevo, aunque si hay varias coincidencias se prefiere la que está en ella, y después la que no tiene caducidad o caduca antes. Otra unidad, otra caducidad, otra ubicación indicada en el item o un envase abierto dan una línea nueva.
- Un item sin producto pasa por su nombre: se usa el producto que el usuario ve con ese nombre o se crea uno propio, como al añadir a la despensa.
- Es todo o nada: si algo falla (por ejemplo, una ubicación que no es suya), no se pasa ningún item.
- Si la lista estaba `ACTIVA` y se queda vacía, pasa a `COMPLETADA`.

La respuesta trae la lista tal como queda y las existencias creadas o sumadas: `{"lista": {...}, "existencias": [...]}`.

## Estructura

```
com.kceno
├── auth           registro, login y emisión de tokens
├── usuario        usuario, preferencias alimentarias y /api/usuarios/me
├── catalogo       categorías, unidades de medida y productos
├── inventario     ubicaciones y existencias de la despensa
├── recomendacion  recomendaciones de la IA y sus ingredientes
├── compra         listas de la compra y sus items
├── config         seguridad, JWT y CORS
└── common         gestión de errores de la API
```

Cada tabla de [`database/schema.sql`](../database/schema.sql) tiene su entidad JPA. La API de recomendaciones se añadirá sobre estas entidades.

## Tests

```bash
./mvnw test
```

Los tests levantan un MySQL 8.4 real con Testcontainers, así que necesitan Docker en marcha.
