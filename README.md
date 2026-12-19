# Kceno

Herramienta para organizar la despensa de casa: qué alimentos hay y dónde, cuándo caducan y qué hay que comprar.

| Carpeta | Qué es |
| --- | --- |
| [`backend/`](backend/README.md) | API REST en Java 21 y Spring Boot sobre MySQL |
| [`frontend/`](frontend/README.md) | Aplicación web en Angular |
| [`database/`](database/README.md) | Esquema de la base de datos |

## Arrancar todo en local

```bash
cd backend && docker compose up -d && ./mvnw spring-boot:run   # API en http://localhost:8080
cd frontend && npm install && npm start                         # Web en http://localhost:4200
```
