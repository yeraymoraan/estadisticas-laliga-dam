# Fuentes y plan de pruebas

## Datos reales

- Football-Data, Primera División: https://www.football-data.co.uk/spainm.php. La aplicación descarga sola los CSV de
  cada temporada y el calendario (`fixtures.csv`) y los guarda en `data/`, que no se sube a GitHub.
- Columnas comunes: Date, HomeTeam, AwayTeam, FTHG, FTAG, HS, AS, HST, AST, HC, AC, HY, AY, HR, AR; algunas temporadas no tienen todas.
- No publicar una copia completa de los archivos originales sin verificar permisos.
- Nunca inventar una estadística ausente: almacenarla como NULL y mostrarla como «N/D».
- El importador guarda **solo partidos terminados**. Los partidos pendientes salen del calendario y no se guardan.
- football-data.org (API REST v4, plan gratuito con clave personal): calendario y jornada oficial de la temporada en curso, y escudos y datos de los clubes desde la 2023/24 (las temporadas anteriores dan 403 en el plan gratuito).
- TheSportsDB (https://www.thesportsdb.com, clave pública de prueba): solo los escudos de los 19 equipos que bajaron antes de 2023. Las direcciones de las imágenes se buscaron una vez con su API y están en `ClubesService`.

## Casos de prueba

Estos casos se escribieron el 16/10/2026, antes de programar. La columna «Resultado» indica cómo se comprobó cada uno.

| # | Caso | Resultado |
|---|---|---|
| 1 | Importar un CSV válido de temporada real y contar equipos/partidos | ✅ 34 temporadas importadas (12.843 partidos); 380 partidos en cada temporada completa de 20 equipos. Pruebas de `CsvPartidosParserTest` |
| 2 | Reimportar el mismo CSV y comprobar que no genera duplicados | ✅ Comprobado en MySQL el 13/11/2026 con 5 temporadas reales; la restricción UNIQUE (temporada, local, visitante) de `partidos` lo impide |
| 3 | Temporada con columnas estadísticas ausentes → NULL | ✅ 2000/01 no trae córners: los 380 partidos quedan con NULL, no con 0 (13/11/2026, `docs/INCIDENCIAS.md`), y en la aplicación salen como «N/D» |
| 4 | Un partido con mismo local/visitante o goles negativos se rechaza | ✅ `PartidoHistoricoTest` y restricciones CHECK de `sql/schema.sql` |
| 5 | Una temporada inexistente muestra listado vacío sin bloquear la aplicación | ✅ El selector solo ofrece temporadas guardadas; un equipo sin partidos en una temporada lo indica (INC-20) |
| 6 | Si MySQL no está activo, la aplicación muestra un error comprensible | ✅ Ventana de aviso; captura `inst_02_error_sin_configurar.png` del manual de instalación |
| 7 | Las medias omiten NULL y muestran el tamaño de muestra | ✅ `EstadisticasEquipoServiceTest` (`losPartidosSinDatoNoCuentanComoCero`); pantalla Equipos con el número de partidos de cada media |
| 8 | Backtest del modelo sin información posterior | ✅ `BacktestingService` y `BacktestingServiceTest`; resultados de 5 temporadas en `docs/MODELO_PREDICCION.md` |

## Evidencias

- Salida de Maven/JUnit: 72 pruebas correctas (02/12/2026), también en cada ejecución de GitHub Actions.
- Capturas de la interfaz: `docs/manuales/img/` (ejecutable real, 02/12/2026).
- Incidencias con cómo se reprodujeron y cómo se comprobó el arreglo: `docs/INCIDENCIAS.md`.
- Capturas de MySQL Workbench en el manual de instalación (pasos 4 y 5, 03/12/2026).
- Prueba beta (04/12/2026): otra persona instaló el ZIP en un ordenador con Windows 11 siguiendo solo el manual de
  instalación; la aplicación funcionó. Se añadió al manual el aviso de MySQL Workbench y el archivo `crear_usuario.sql`.
