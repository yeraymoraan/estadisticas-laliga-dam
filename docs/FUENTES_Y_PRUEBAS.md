# Fuentes y plan de pruebas

## Datos reales

- Football-Data, Primera División: https://www.football-data.co.uk/spainm.php. Uso de CSV descargados manualmente, respetando condiciones y límites del proveedor.
- Columnas comunes: Date, HomeTeam, AwayTeam, FTHG, FTAG, HS, AS, HST, AST, HC, AC, HY, AY, HR, AR; algunas temporadas no tienen todas.
- No publicar una copia completa de los archivos originales sin verificar permisos.
- Nunca inventar una estadística ausente: almacenarla como NULL.
- Para jornadas futuras se analizará una API REST legítima. El importador de esta fase se destina **solo a partidos terminados**.
- football-data.org (API REST v4, plan gratuito con clave personal): calendario y jornada oficial de la temporada en curso, y escudos y datos de los clubes desde la 2023/24 (las temporadas anteriores dan 403 en el plan gratuito).
- TheSportsDB (https://www.thesportsdb.com, clave pública de prueba): solo los escudos de los 19 equipos que bajaron antes de 2023. Las direcciones de las imágenes se buscaron una vez con su API y están en `ClubesService`.

## Casos de prueba previstos

1. Importar un CSV válido de temporada real y contar equipos/partidos.
2. Reimportar el mismo CSV y comprobar que no genera duplicados.
3. Introducir una temporada con columnas estadísticas ausentes y comprobar NULL.
4. Un partido con mismo local/visitante o goles negativos se rechaza.
5. Una temporada inexistente muestra listado vacío sin bloquear la aplicación.
6. Si MySQL no está activo, la aplicación muestra un error comprensible.
7. Las medias omiten NULL y muestran el tamaño de muestra.
8. Backtest del modelo: ocultar partidos futuros en cada fecha y medir aciertos/calibración, sin utilizar información posterior.

**Evidencias pendientes:** capturas de UI, salida de Maven/JUnit, exportación SQL e informe de prueba en Windows.
