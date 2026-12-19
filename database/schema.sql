-- Kceno: esquema inicial de la base de datos (MySQL 8, InnoDB, utf8mb4)
-- Pensado como primera migración de Flyway: V1__esquema_inicial.sql

SET NAMES utf8mb4;

-- ============================================================
-- Usuarios
-- ============================================================

CREATE TABLE usuario (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    email          VARCHAR(255) NOT NULL,
    password_hash  VARCHAR(255) NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    activo         BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_usuario_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE preferencia_alimentaria (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id  BIGINT       NOT NULL,
    tipo        ENUM('ALERGIA','INTOLERANCIA','DIETA','NO_ME_GUSTA') NOT NULL,
    valor       VARCHAR(100) NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_preferencia (usuario_id, tipo, valor),
    CONSTRAINT fk_preferencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================
-- Catálogo
-- ============================================================

CREATE TABLE categoria (
    id      BIGINT      NOT NULL AUTO_INCREMENT,
    nombre  VARCHAR(80) NOT NULL,
    icono   VARCHAR(50) NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_categoria_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE unidad_medida (
    id      BIGINT      NOT NULL AUTO_INCREMENT,
    codigo  VARCHAR(10) NOT NULL,
    nombre  VARCHAR(50) NOT NULL,
    tipo    ENUM('MASA','VOLUMEN','UNIDAD') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_unidad_codigo (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE producto (
    id                 BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id         BIGINT       NULL COMMENT 'NULL = catálogo común de Kceno',
    categoria_id       BIGINT       NULL,
    unidad_defecto_id  BIGINT       NULL,
    nombre             VARCHAR(150) NOT NULL,
    codigo_barras      VARCHAR(32)  NULL,
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_producto_usuario_nombre (usuario_id, nombre),
    KEY idx_producto_nombre (nombre),
    KEY idx_producto_codigo_barras (codigo_barras),
    CONSTRAINT fk_producto_usuario   FOREIGN KEY (usuario_id)        REFERENCES usuario (id)       ON DELETE CASCADE,
    CONSTRAINT fk_producto_categoria FOREIGN KEY (categoria_id)      REFERENCES categoria (id)     ON DELETE SET NULL,
    CONSTRAINT fk_producto_unidad    FOREIGN KEY (unidad_defecto_id) REFERENCES unidad_medida (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================
-- Inventario
-- ============================================================

CREATE TABLE ubicacion (
    id        BIGINT      NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT     NOT NULL,
    nombre    VARCHAR(80) NOT NULL,
    tipo      ENUM('DESPENSA','NEVERA','CONGELADOR','OTRO') NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_ubicacion_usuario_nombre (usuario_id, nombre),
    CONSTRAINT fk_ubicacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE existencia (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    usuario_id       BIGINT        NOT NULL,
    producto_id      BIGINT        NOT NULL,
    ubicacion_id     BIGINT        NULL,
    unidad_id        BIGINT        NOT NULL,
    cantidad         DECIMAL(10,2) NOT NULL,
    fecha_caducidad  DATE          NULL,
    fecha_compra     DATE          NULL,
    abierto          BOOLEAN       NOT NULL DEFAULT FALSE,
    notas            VARCHAR(255)  NULL,
    created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_existencia_usuario_caducidad (usuario_id, fecha_caducidad),
    KEY idx_existencia_producto (producto_id),
    CONSTRAINT chk_existencia_cantidad CHECK (cantidad >= 0),
    CONSTRAINT fk_existencia_usuario   FOREIGN KEY (usuario_id)   REFERENCES usuario (id)       ON DELETE CASCADE,
    CONSTRAINT fk_existencia_producto  FOREIGN KEY (producto_id)  REFERENCES producto (id),
    CONSTRAINT fk_existencia_ubicacion FOREIGN KEY (ubicacion_id) REFERENCES ubicacion (id)     ON DELETE SET NULL,
    CONSTRAINT fk_existencia_unidad    FOREIGN KEY (unidad_id)    REFERENCES unidad_medida (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================
-- Recomendaciones de IA
-- ============================================================

CREATE TABLE recomendacion (
    id                  BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id          BIGINT       NOT NULL,
    tipo_comida         ENUM('DESAYUNO','COMIDA','MERIENDA','CENA') NOT NULL,
    titulo              VARCHAR(200) NOT NULL,
    descripcion         TEXT         NULL,
    instrucciones       TEXT         NULL,
    tiempo_min          SMALLINT     NULL,
    raciones            TINYINT      NULL,
    estado              ENUM('SUGERIDA','GUARDADA','COCINADA','DESCARTADA') NOT NULL DEFAULT 'SUGERIDA',
    valoracion          TINYINT      NULL,
    modelo_ia           VARCHAR(100) NULL,
    contexto_json       JSON         NULL COMMENT 'Inventario y preferencias enviados a la IA',
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_recomendacion_usuario_fecha (usuario_id, created_at),
    CONSTRAINT chk_recomendacion_valoracion CHECK (valoracion IS NULL OR valoracion BETWEEN 1 AND 5),
    CONSTRAINT fk_recomendacion_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE recomendacion_ingrediente (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    recomendacion_id  BIGINT        NOT NULL,
    producto_id       BIGINT        NULL COMMENT 'Si se reconoce en el catálogo',
    unidad_id         BIGINT        NULL,
    nombre            VARCHAR(150)  NOT NULL,
    cantidad          DECIMAL(10,2) NULL,
    disponible        BOOLEAN       NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    KEY idx_rec_ingrediente_rec (recomendacion_id),
    CONSTRAINT fk_rec_ingrediente_rec      FOREIGN KEY (recomendacion_id) REFERENCES recomendacion (id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_ingrediente_producto FOREIGN KEY (producto_id)      REFERENCES producto (id)      ON DELETE SET NULL,
    CONSTRAINT fk_rec_ingrediente_unidad   FOREIGN KEY (unidad_id)        REFERENCES unidad_medida (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================
-- Lista de la compra
-- ============================================================

CREATE TABLE lista_compra (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    usuario_id     BIGINT       NOT NULL,
    nombre         VARCHAR(100) NOT NULL,
    estado         ENUM('ACTIVA','COMPLETADA','ARCHIVADA') NOT NULL DEFAULT 'ACTIVA',
    completada_at  DATETIME     NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lista_compra_usuario_estado (usuario_id, estado),
    CONSTRAINT fk_lista_compra_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE lista_compra_item (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    lista_compra_id   BIGINT        NOT NULL,
    producto_id       BIGINT        NULL,
    unidad_id         BIGINT        NULL,
    recomendacion_id  BIGINT        NULL,
    nombre            VARCHAR(150)  NOT NULL,
    cantidad          DECIMAL(10,2) NULL,
    comprado          BOOLEAN       NOT NULL DEFAULT FALSE,
    origen            ENUM('MANUAL','RECOMENDACION','STOCK_BAJO') NOT NULL DEFAULT 'MANUAL',
    created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_lista_item_lista (lista_compra_id),
    CONSTRAINT fk_lista_item_lista    FOREIGN KEY (lista_compra_id)  REFERENCES lista_compra (id)  ON DELETE CASCADE,
    CONSTRAINT fk_lista_item_producto FOREIGN KEY (producto_id)      REFERENCES producto (id)      ON DELETE SET NULL,
    CONSTRAINT fk_lista_item_unidad   FOREIGN KEY (unidad_id)        REFERENCES unidad_medida (id),
    CONSTRAINT fk_lista_item_rec      FOREIGN KEY (recomendacion_id) REFERENCES recomendacion (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ============================================================
-- Datos iniciales
-- ============================================================

INSERT INTO unidad_medida (codigo, nombre, tipo) VALUES
    ('g',   'gramos',     'MASA'),
    ('kg',  'kilogramos', 'MASA'),
    ('ml',  'mililitros', 'VOLUMEN'),
    ('l',   'litros',     'VOLUMEN'),
    ('ud',  'unidades',   'UNIDAD'),
    ('paq', 'paquetes',   'UNIDAD');

INSERT INTO categoria (nombre) VALUES
    ('Lácteos y huevos'), ('Frutas'), ('Verduras y hortalizas'), ('Carnes'),
    ('Pescados y mariscos'), ('Panadería y cereales'), ('Legumbres'),
    ('Pasta y arroz'), ('Conservas'), ('Congelados'), ('Bebidas'),
    ('Especias y condimentos'), ('Aceites y salsas'), ('Dulces y snacks'), ('Otros');
