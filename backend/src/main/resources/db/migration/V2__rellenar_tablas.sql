
-- Inserciones iniciales para kceno
-- 1) Unidades
INSERT INTO units (id, name, symbol, notes) VALUES
(1,'gramo','g',NULL),
(2,'kilogramo','kg',NULL),
(3,'unidad','u',NULL),
(4,'mililitro','ml',NULL),
(5,'litro','l',NULL),
(6,'cucharada','cuchr',NULL),
(7,'cucharadita','cuchrdt',NULL),
(8,'taza','cup',NULL);

-- 2) Usuario demo
INSERT INTO users (id, username, email, password_hash, created_at) VALUES
(1, 'demo', 'demo@example.com', '$2a$10$placeholderhash........', NOW());

-- 3) Productos básicos (ids fijos para las recetas de ejemplo)
INSERT INTO products (id, name, description, category, default_unit_id, barcode, created_at) VALUES
(1,'Huevos','Huevos grandes','Lácteos',3,NULL,NOW()),
(2,'Leche','Leche entera 1L','Lácteos',4,NULL,NOW()),
(3,'Harina','Harina de trigo','Panadería',1,NULL,NOW()),
(4,'Azúcar','Azúcar blanca','Despensa',1,NULL,NOW()),
(5,'Mantequilla','Mantequilla','Lácteos',1,NULL,NOW()),
(6,'Pan','Barra de pan','Panadería',3,NULL,NOW()),
(7,'Tomate','Tomate fresco','Verduras',3,NULL,NOW()),
(8,'Lechuga','Lechuga','Verduras',3,NULL,NOW()),
(9,'Queso','Queso rallado','Lácteos',1,NULL,NOW()),
(10,'Pechuga de pollo','Pechuga sin hueso','Carnes',1,NULL,NOW()),
(11,'Arroz','Arroz blanco','Cereales',1,NULL,NOW()),
(12,'Pasta','Pasta seca','Cereales',1,NULL,NOW()),
(13,'Aceite de oliva','Aceite virgen extra','Aceites',4,NULL,NOW()),
(14,'Yogur','Yogur natural','Lácteos',3,NULL,NOW()),
(15,'Plátano','Plátano maduro','Frutas',3,NULL,NOW()),
(16,'Manzana','Manzana','Frutas',3,NULL,NOW()),
(17,'Café','Café molido','Bebidas',1,NULL,NOW()),
(18,'Té','Té en hojas','Bebidas',1,NULL,NOW()),
(19,'Jamón','Jamón cocido','Charcutería',1,NULL,NOW());

-- 4) Despensa inicial del usuario demo
INSERT INTO pantry_items (user_id, product_id, quantity, unit_id, acquired_at, expiration_date, location) VALUES
(1,1,6,3,NOW(),NULL,'nevera'),    -- 6 huevos
(1,2,1000,4,NOW(),NULL,'nevera'), -- 1000 ml leche
(1,3,1000,1,NOW(),NULL,'despensa'),-- 1000 g harina
(1,4,500,1,NOW(),NULL,'despensa'), -- 500 g azúcar
(1,5,200,1,NOW(),NULL,'nevera'),  -- 200 g mantequilla
(1,6,1,3,NOW(),NULL,'despensa'),   -- 1 pan
(1,7,4,3,NOW(),NULL,'nevera'),   -- 4 tomates
(1,8,1,3,NOW(),NULL,'nevera'),   -- 1 lechuga
(1,9,200,1,NOW(),NULL,'nevera'), -- 200 g queso
(1,10,500,1,NOW(),NULL,'nevera'),-- 500 g pollo
(1,11,2000,1,NOW(),NULL,'despensa'),-- 2000 g arroz
(1,12,500,1,NOW(),NULL,'despensa'),-- 500 g pasta
(1,13,250,4,NOW(),NULL,'despensa'),-- 250 ml aceite
(1,14,4,3,NOW(),NULL,'nevera'),  -- 4 yogures
(1,15,6,3,NOW(),NULL,'frutero'), -- 6 plátanos
(1,16,4,3,NOW(),NULL,'frutero'), -- 4 manzanas
(1,17,250,1,NOW(),NULL,'despensa'),-- 250 g café
(1,18,50,1,NOW(),NULL,'despensa'), -- 50 g té
(1,19,200,1,NOW(),NULL,'nevera'); -- 200 g jamón

-- 5) Recetas de ejemplo
INSERT INTO recipes (id, name, instructions, servings, prep_minutes, cook_minutes, meal_type_id, difficulty, is_public, created_by, created_at) VALUES
(1,'Tortilla francesa','Batir los huevos. Derretir mantequilla en sartén. Cuajar los huevos 2-3 minutos.',2,5,5,1,1,1,1,NOW()),
(2,'Sándwich jamón y queso','Tostar pan, añadir jamón y queso. Servir caliente o frío.',1,5,2,1,1,1,1,NOW()),
(3,'Ensalada rápida','Cortar tomate y lechuga, aliñar con aceite y sal.',2,5,0,2,1,1,1,NOW()),
(4,'Arroz con pollo','Sofreír pollo, añadir arroz y agua, cocinar hasta que el arroz esté tierno.',4,15,30,2,2,1,1,NOW());

-- 6) Ingredientes por receta
INSERT INTO recipe_ingredients (recipe_id, product_id, quantity, unit_id, optional) VALUES
-- Tortilla: huevos + mantequilla
(1,1,2,3,0), -- 2 huevos
(1,5,10,1,0), -- 10 g mantequilla

-- Sándwich: pan + jamón + queso
(2,6,2,3,0), -- 2 rebanadas/piezas de pan
(2,19,50,1,0), -- 50 g jamón
(2,9,30,1,0), -- 30 g queso

-- Ensalada: tomate + lechuga + aceite
(3,7,2,3,0), -- 2 tomates
(3,8,1,3,0), -- 1 lechuga
(3,13,15,4,0), -- 15 ml aceite

-- Arroz con pollo: arroz + pollo + aceite + sal (sal no definida como producto)
(4,11,200,1,0), -- 200 g arroz
(4,10,300,1,0), -- 300 g pollo
(4,13,15,4,0); -- 15 ml aceite

-- 7) Etiquetas y mapeo (tags)
INSERT INTO recipe_tags (id, name) VALUES
(1,'rápido'),
(2,'saludable'),
(3,'vegetariano');

INSERT INTO recipe_tag_map (recipe_id, tag_id) VALUES
(1,1), -- tortilla: rápido
(2,1), -- sándwich: rápido
(3,1),(3,2),(3,3), -- ensalada: rápido, saludable, vegetariano
(4,2); -- arroz con pollo: saludable

-- Fin de llenado inicial

