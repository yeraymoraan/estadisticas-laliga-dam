-- LaLiga Stats · Usuario de la aplicación (paso 5 del manual de instalación)
-- Ejecutar con root después de schema.sql.
-- IMPORTANTE: cambiar TU_CLAVE por una contraseña antes de ejecutarlo, y poner la misma en laliga.properties.
-- El usuario solo puede leer y escribir datos, no crear ni borrar tablas (mínimo privilegio).
CREATE USER 'laliga_app'@'localhost' IDENTIFIED BY 'TU_CLAVE';
GRANT SELECT, INSERT, UPDATE, DELETE ON laliga_dam.* TO 'laliga_app'@'localhost';
