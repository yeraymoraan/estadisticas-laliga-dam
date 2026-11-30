-- LaLiga Stats · Corrección de INC-09 · MySQL 8+
-- En el CSV de 1998/99 Football-Data escribe "Villareal" (una sola "r") y el importador lo guardó
-- como un equipo distinto de "Villarreal". Este script pasa sus partidos al equipo correcto y
-- borra el duplicado. Desde que CsvPartidosParser corrige el nombre, ya no vuelve a pasar.
-- Se puede ejecutar más de una vez: si ya no existe "Villareal", no cambia nada.
USE laliga_dam;

START TRANSACTION;

SET @correcto = (SELECT id FROM equipos WHERE nombre = 'Villarreal');
SET @duplicado = (SELECT id FROM equipos WHERE nombre = 'Villareal');

UPDATE partidos SET equipo_local_id = @correcto WHERE equipo_local_id = @duplicado;
UPDATE partidos SET equipo_visitante_id = @correcto WHERE equipo_visitante_id = @duplicado;
UPDATE participantes SET equipo_id = @correcto WHERE equipo_id = @duplicado;
DELETE FROM equipos WHERE id = @duplicado;

COMMIT;
