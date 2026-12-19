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
| `KCENO_CORS_ORIGENES` | `http://localhost:4200` | Orígenes del front de Angular, separados por comas |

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

Cada tabla de [`database/schema.sql`](../database/schema.sql) tiene su entidad JPA. Las APIs de despensa, recomendaciones y lista de la compra se añadirán sobre estas entidades.

## Tests

```bash
./mvnw test
```

Los tests levantan un MySQL 8.4 real con Testcontainers, así que necesitan Docker en marcha.
