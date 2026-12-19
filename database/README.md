# Base de datos de Kceno

Esquema MySQL 8 (InnoDB, utf8mb4) para Kceno. Cada usuario tiene su propia despensa: ubicaciones, existencias, productos propios, recomendaciones de IA y listas de la compra cuelgan de `usuario`.

El script completo está en [`schema.sql`](schema.sql). El backend lo aplica como primera migración de Flyway en [`backend/src/main/resources/db/migration/V1__esquema_inicial.sql`](../backend/src/main/resources/db/migration/V1__esquema_inicial.sql). A partir de ahora, los cambios de esquema van en migraciones nuevas dentro del backend.

## Diagrama entidad-relación

```mermaid
erDiagram
    usuario ||--o{ preferencia_alimentaria : tiene
    usuario ||--o{ producto : "productos propios"
    usuario ||--o{ ubicacion : tiene
    usuario ||--o{ existencia : tiene
    usuario ||--o{ recomendacion : pide
    usuario ||--o{ lista_compra : tiene
    categoria ||--o{ producto : agrupa
    unidad_medida ||--o{ producto : "unidad por defecto"
    unidad_medida ||--o{ existencia : mide
    producto ||--o{ existencia : "se guarda como"
    ubicacion ||--o{ existencia : contiene
    recomendacion ||--o{ recomendacion_ingrediente : usa
    producto |o--o{ recomendacion_ingrediente : "se reconoce como"
    lista_compra ||--o{ lista_compra_item : contiene
    recomendacion |o--o{ lista_compra_item : "lo que falta"
    producto |o--o{ lista_compra_item : "se reconoce como"
```

## Tablas

| Tabla | Para qué sirve |
| --- | --- |
| `usuario` | Cuenta de acceso y dueño de la despensa |
| `preferencia_alimentaria` | Alergias, intolerancias, dietas y gustos que la IA tiene en cuenta |
| `categoria` | Lácteos, frutas, carnes, conservas… |
| `unidad_medida` | g, kg, ml, l, unidades, paquetes |
| `producto` | Qué es un alimento. Con `usuario_id` nulo forma parte del catálogo común |
| `ubicacion` | Despensa, nevera, congelador… de cada usuario |
| `existencia` | Cuánto hay de un producto, dónde está y cuándo caduca |
| `recomendacion` | Plato propuesto por la IA (desayuno, comida, merienda o cena) |
| `recomendacion_ingrediente` | Ingredientes del plato, marcando si están disponibles |
| `lista_compra` | Una lista de la compra |
| `lista_compra_item` | Cada cosa que hay que comprar, con su origen (manual, recomendación o stock bajo) |

## Cómo encaja la IA

1. El usuario pide una recomendación para un tipo de comida.
2. El backend reúne sus existencias (priorizando lo que caduca antes), sus preferencias alimentarias y sus últimas recomendaciones.
3. Envía ese contexto al modelo y pide la respuesta en JSON.
4. Guarda la `recomendacion` (con el contexto en `contexto_json`) y sus `recomendacion_ingrediente`, marcando `disponible` según las existencias.
5. Lo que falta puede pasar a la lista de la compra como `lista_compra_item` con origen `RECOMENDACION`.
6. Si el plato se marca como `COCINADA`, el backend descuenta los ingredientes de las existencias.
