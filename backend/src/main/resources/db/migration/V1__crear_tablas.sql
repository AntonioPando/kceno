-- DDL de la base de datos para la aplicación kceno (MySQL 8+, InnoDB, utf8mb4)
-- Crea tablas, índices y datos iniciales para meal_types

-- Remove NO_AUTO_CREATE_USER (unsupported in MySQL 8+)
SET sql_mode = 'STRICT_TRANS_TABLES,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';
SET time_zone = '+00:00';

-- Usuarios
CREATE TABLE IF NOT EXISTS users (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	username VARCHAR(100) NOT NULL UNIQUE,
	email VARCHAR(200),
	password_hash VARCHAR(255),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Unidades (gramos, unidad, ml, etc.)
CREATE TABLE IF NOT EXISTS units (
	id INT AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(50) NOT NULL,
	symbol VARCHAR(20),
	notes TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Productos / alimentos
CREATE TABLE IF NOT EXISTS products (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(200) NOT NULL,
	description TEXT,
	category VARCHAR(100),
	default_unit_id INT,
	barcode VARCHAR(100),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT fk_products_unit FOREIGN KEY (default_unit_id) REFERENCES units(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Compras realizadas por el usuario (histórico)
CREATE TABLE IF NOT EXISTS purchases (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	user_id BIGINT,
	product_id BIGINT,
	quantity DECIMAL(12,3) NOT NULL,
	unit_id INT,
	purchased_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	expiration_date DATE,
	price DECIMAL(10,2),
	store VARCHAR(200),
	notes TEXT,
	CONSTRAINT fk_purchases_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
	CONSTRAINT fk_purchases_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL,
	CONSTRAINT fk_purchases_unit FOREIGN KEY (unit_id) REFERENCES units(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Inventario/Despensa actual del usuario (estado actual)
CREATE TABLE IF NOT EXISTS pantry_items (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	user_id BIGINT,
	product_id BIGINT,
	quantity DECIMAL(12,3) NOT NULL,
	unit_id INT,
	acquired_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	expiration_date DATE,
	location VARCHAR(100),
	updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
	CONSTRAINT fk_pantry_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
	CONSTRAINT fk_pantry_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE,
	CONSTRAINT fk_pantry_unit FOREIGN KEY (unit_id) REFERENCES units(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_pantry_user_product ON pantry_items(user_id, product_id);
CREATE INDEX idx_pantry_user ON pantry_items(user_id);

-- Tipos de comida (Desayuno, Comida, Merienda, Cena, Tentempié)
CREATE TABLE IF NOT EXISTS meal_types (
	id SMALLINT PRIMARY KEY,
	name VARCHAR(50) UNIQUE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO meal_types (id, name) VALUES
(1,'Desayuno'),(2,'Comida'),(3,'Merienda'),(4,'Cena'),(5,'Tentempié')
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Recetas
CREATE TABLE IF NOT EXISTS recipes (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(255) NOT NULL,
	instructions TEXT,
	servings INT DEFAULT 1,
	prep_minutes INT,
	cook_minutes INT,
	meal_type_id SMALLINT,
	difficulty SMALLINT,
	is_public TINYINT(1) DEFAULT 1,
	created_by BIGINT,
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT fk_recipes_mealtype FOREIGN KEY (meal_type_id) REFERENCES meal_types(id),
	CONSTRAINT fk_recipes_user FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_recipes_mealtype ON recipes(meal_type_id);

-- Ingredientes de recetas
CREATE TABLE IF NOT EXISTS recipe_ingredients (
	recipe_id BIGINT,
	product_id BIGINT,
	quantity DECIMAL(12,3) NOT NULL,
	unit_id INT,
	optional TINYINT(1) DEFAULT 0,
	PRIMARY KEY (recipe_id, product_id),
	CONSTRAINT fk_ri_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
	CONSTRAINT fk_ri_product FOREIGN KEY (product_id) REFERENCES products(id),
	CONSTRAINT fk_ri_unit FOREIGN KEY (unit_id) REFERENCES units(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE INDEX idx_recipe_ingredients_product ON recipe_ingredients(product_id);

-- Etiquetas para recetas
CREATE TABLE IF NOT EXISTS recipe_tags (
	id INT AUTO_INCREMENT PRIMARY KEY,
	name VARCHAR(100) UNIQUE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS recipe_tag_map (
	recipe_id BIGINT,
	tag_id INT,
	PRIMARY KEY (recipe_id, tag_id),
	CONSTRAINT fk_rtm_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(id) ON DELETE CASCADE,
	CONSTRAINT fk_rtm_tag FOREIGN KEY (tag_id) REFERENCES recipe_tags(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Registro de sugerencias realizadas al usuario
CREATE TABLE IF NOT EXISTS suggestion_logs (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	user_id BIGINT,
	recipe_id BIGINT,
	score DECIMAL(6,4),
	created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
	CONSTRAINT fk_sugg_user FOREIGN KEY (user_id) REFERENCES users(id),
	CONSTRAINT fk_sugg_recipe FOREIGN KEY (recipe_id) REFERENCES recipes(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Opcional: tabla para conversiones de unidades si la app la usa (factores relativos a una unidad base)
CREATE TABLE IF NOT EXISTS unit_conversions (
	id INT AUTO_INCREMENT PRIMARY KEY,
	from_unit_id INT NOT NULL,
	to_unit_id INT NOT NULL,
	factor DECIMAL(24,12) NOT NULL,
	CONSTRAINT fk_uc_from FOREIGN KEY (from_unit_id) REFERENCES units(id) ON DELETE CASCADE,
	CONSTRAINT fk_uc_to FOREIGN KEY (to_unit_id) REFERENCES units(id) ON DELETE CASCADE,
	UNIQUE KEY u_from_to (from_unit_id, to_unit_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Fin del DDL

