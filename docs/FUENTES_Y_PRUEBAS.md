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
| 6 | Si MySQL no está activo, la aplicación muestra un error comprensible | ✅ 04/12/2026, con el servicio de MySQL parado: «No se puede acceder a MySQL: Communications link failure» y la aplicación no se cuelga (el detalle técnico sale en inglés). Antes aquí se citaba la captura del aviso sin configuración, que no probaba este caso |
| 7 | Las medias omiten NULL y muestran el tamaño de muestra | ✅ `EstadisticasEquipoServiceTest` (`losPartidosSinDatoNoCuentanComoCero`); pantalla Equipos con el número de partidos de cada media |
| 8 | Backtest del modelo sin información posterior | ✅ `BacktestingService` y `BacktestingServiceTest`; resultados de 5 temporadas en `docs/MODELO_PREDICCION.md` |

## Matriz actual de casos de prueba

Los 8 casos de arriba son del principio del proyecto. Esta matriz cubre la aplicación terminada; es la misma que la de la memoria.

| Caso | Qué se prueba | Resultado esperado | Resultado y evidencia |
|---|---|---|---|
| CP-01 | Actualizar los datos al abrir (RF-08) | Descarga solo las temporadas que faltan y no duplica partidos | ✅ 34 temporadas y 12.843 partidos en MySQL (02/12/2026); volver a importar no duplica (restricción `UNIQUE`). Pruebas `conLaBaseVaciaSeDescargaTodoElHistorico`, `conTodoGuardadoSoloSeDescargaLaTemporadaEnCurso` y `siFaltaUnaTemporadaAntiguaSeDescargaTambien` |
| CP-02 | Leer CSV reales con problemas | Acepta columnas sin nombre, fechas de dos cifras y nombres mal escritos; rechaza goles negativos y un equipo contra sí mismo | ✅ `CsvPartidosParserTest` (4 pruebas) y `PartidoHistoricoTest` (2); incidencias INC-02, INC-08 e INC-09 |
| CP-03 | Próxima jornada con partidos adelantados o aplazados (RF-07) | Pide la jornada siguiente a la API cuando la del CSV está jugada e incluye los adelantados | ✅ `PrediccionServiceTest` (4 pruebas) e `incluyeLosPartidosDeOtrasJornadasQueSeJueganEsaSemana`; INC-14 e INC-22; figura 8 del manual de usuario |
| CP-04 | Predecir un partido sin fuga de información | Solo usa partidos anteriores a su fecha y las probabilidades suman 100 % | ✅ `noUsaPartidosDelMismoDiaNiPosteriores`, `lasProbabilidadesSumanCien` y `formulaDePoissonCoincideConElCalculoAMano`; backtesting de 5 temporadas |
| CP-05 | Simular el final de la temporada (RF-06) | Con la misma semilla sale lo mismo y hay un solo campeón por temporada | ✅ `SimulacionServiceTest` (6 pruebas); con los datos del 1/10/2025 daba al Barcelona, campeón real de 2025/26, un 80,9 % |
| CP-06 | Clasificación con empates a puntos (RF-09) | Desempata como el reglamento; antes de 1995/96 la victoria vale 2 puntos | ✅ `desempataPorEnfrentamientosDirectos` y `antesDe1995LaVictoriaValiaDosPuntos`; comparada con la oficial de 2024/25 (INC-07) |
| CP-07 | Filtrar partidos por equipo, campo y fechas (RF-03) | Solo salen los partidos que cumplen todos los filtros | ✅ `FiltroPartidosTest` (4 pruebas); figura 13 del manual de usuario |
| CP-08 | Medias de un equipo con datos que faltan (RF-04) | Un dato que no existe no cuenta como 0 y sale «N/D» | ✅ `losPartidosSinDatoNoCuentanComoCero`; la 2000/01 sin córners queda con `NULL` en sus 380 partidos |
| CP-09 | Elegir un equipo en una temporada en la que no estaba en Primera | La ficha lo dice y no cambia de equipo | ✅ `sinPartidosDiceQueJugoEnUnaDivisionInferior`; INC-13; figura 15 del manual de usuario |
| CP-10 | Pasar de un equipo a otro en Equipos | La tabla de partidos se vuelve a pintar para el equipo nuevo | ✅ Comprobado en la aplicación al pasar del Athletic al Barcelona (INC-29) |
| CP-11 | Cambiar de pantalla y de temporada y pulsar Volver (RF-10) | Vuelve a la pantalla y la temporada de antes; con las flechas del teclado también cambia de pantalla | ✅ Comprobado en la aplicación (INC-25) |
| CP-12 | Abrir la aplicación sin configurar la conexión | Un aviso que dice qué falta | ✅ Figura 7 del manual de instalación; `ConexionMySqlTest` (3 pruebas) |
| CP-13 | Abrir la aplicación con el servicio de MySQL parado | Un aviso comprensible y la aplicación no se cuelga | ✅ 04/12/2026: «No se puede acceder a MySQL: Communications link failure» y la pantalla lo explica. El detalle técnico de debajo sale en inglés, como lo da el conector |
| CP-14 | Abrir la aplicación sin internet, con datos guardados | Funciona con lo guardado y avisa de que no hay conexión | ✅ 04/12/2026: las cinco pantallas funcionan (Próxima jornada con el calendario guardado y los escudos guardados) y el estado dice «no hay conexión con www.football-data.co.uk» |
| CP-15 | Abrir la aplicación sin internet y sin ningún dato descargado | Un mensaje claro en Próxima jornada | ✅ 04/12/2026, tras corregir INC-30: «no hay conexión a internet y todavía no hay ningún calendario guardado». Prueba `sinConexionElErrorDiceQueNoHayConexion` |
| CP-16 | Accesibilidad | Contraste WCAG 2.1 AA, foco visible con el teclado y nada cortado con la ventana en su tamaño mínimo | ✅ 17 parejas de colores medidas (INC-23); comprobado en la aplicación (INC-24, INC-25 e INC-26) |
| CP-17 | Instalar en otro ordenador solo con el manual | La aplicación se instala y funciona | ✅ Prueba beta del 4/12/2026 en un ordenador con Windows 11 |
| CP-18 | Usar lo que se entrega | El ejecutable funciona desde una carpeta nueva y el código fuente compila solo | ✅ 04/12/2026: el `LaLigaStats.zip` de la entrega descarga los datos y los escudos; el `Codigo fuente.zip`, descomprimido aparte, compila y pasa las 73 pruebas |

## Evidencias

- Salida de Maven/JUnit: 73 pruebas correctas (04/12/2026), también en cada ejecución de GitHub Actions.
- Capturas de la interfaz: `docs/manuales/img/` (ejecutable real, 02/12/2026).
- Incidencias con cómo se reprodujeron y cómo se comprobó el arreglo: `docs/INCIDENCIAS.md`.
- Capturas de MySQL Workbench en el manual de instalación (pasos 4 y 5, 03/12/2026).
- Prueba beta (04/12/2026): otra persona instaló el ZIP en un ordenador con Windows 11 siguiendo solo el manual de
  instalación; la aplicación funcionó. Se añadió al manual el aviso de MySQL Workbench y el archivo `crear_usuario.sql`.
