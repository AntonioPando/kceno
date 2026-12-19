-- Los usuarios nuevos reciben Despensa, Nevera y Congelador al registrarse (AuthService).
-- Esta migración se los da también a los que ya existían y aún no tienen ninguna ubicación.
INSERT INTO ubicacion (usuario_id, nombre, tipo)
SELECT u.id, d.nombre, d.tipo
FROM usuario u
CROSS JOIN (
    SELECT 'Despensa' AS nombre, 'DESPENSA' AS tipo
    UNION ALL SELECT 'Nevera', 'NEVERA'
    UNION ALL SELECT 'Congelador', 'CONGELADOR'
) d
WHERE NOT EXISTS (SELECT 1 FROM ubicacion x WHERE x.usuario_id = u.id);
