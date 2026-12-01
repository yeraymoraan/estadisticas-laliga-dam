# Registro de incidencias

Cada incidencia indica cómo se detectó, la evidencia y su estado. Solo se registran problemas reproducidos.

| ID | Fecha | Descripción | Cómo se reprodujo | Estado |
|---|---|---|---|---|
| INC-13 | 01/12/2026 | Pantalla Equipos: (1) los equipos que ya no están en Primera salen sin escudo, con el círculo de iniciales; solo había 20 escudos, los de la temporada en curso. (2) Al cambiar a una temporada en la que el equipo elegido no jugó en Primera, el selector se cambiaba solo al primer equipo de la lista y parecía otro equipo. | (1) `data/escudos` tenía 20 PNG; los 48 equipos del histórico se sacaron de los CSV. La API de football-data.org responde a `/competitions/PD/teams?season=2023`, `2024` y `2025`, y con `2022` o anteriores da 403 (plan gratuito). (2) `VistaEquipos.mostrar` elegía `equipos.get(0)` si el equipo no estaba en la temporada; lo comunicó el alumno al probar el ejecutable. | Resuelta (01/12/2026): `ClubesService` guarda también los equipos de las temporadas pasadas que da el plan gratuito (`data/clubes_2023.json`...) y descarga de TheSportsDB los escudos de los 19 equipos que bajaron antes de 2023 (direcciones buscadas una vez en su API y guardadas en el código, porque su API corta con 429). Cinco de esos clubes desaparecieron (Logroñés, Lleida, Mérida, Extremadura, Salamanca) y su escudo es el del club que se fundó después; la ficha lo avisa. El selector mantiene el equipo (se añade al final de la lista de esa temporada y se pone una lista nueva, porque con `getItems().setAll` JavaFX dejaba el selector en blanco) y la ficha dice «No jugó en Primera». Comprobado en la aplicación: 48 escudos descargados; Logroñés en 1996/97 con su escudo y, al pasar a 2026/27, sigue elegido con «No jugó en Primera»; Atlético de 2026/27 a 1996/97 sigue elegido. Pruebas `losEquiposQueBajaronAntesDe2023TienenEscudoEnTheSportsDb`, `avisaDeLosClubesDesaparecidos`, `traduceLosEquiposDeTemporadasPasadas` y `sinFichaDelClubLoExplicaYAvisaSiElEscudoEsDelHeredero`. |
| INC-01 | 13/11/2026 | Ejecutar `App` directamente (botón Run de IntelliJ sobre `main`) falla: *JavaFX runtime components are missing*. | `java -cp target/classes;<dependencias> es.fraydiegotadeo.laliga.App` | Resuelta: clase `Launcher` + configuración `.run/LaLiga App.run.xml`. Arranque verificado. |
| INC-02 | 13/11/2026 | El parser rechaza el CSV real de 1995/96: *A header name is missing* (la cabecera termina en columnas vacías `,,,,`). | Lectura de `data/SP1_9596.csv` (football-data.co.uk) con `CsvPartidosParser`. Reproducida el 23/11/2026 con la prueba `aceptaColumnasSinNombre`. | Resuelta (23/11/2026): `setAllowMissingColumnNames(true)` + `DuplicateHeaderMode.ALLOW_EMPTY`. |
| INC-03 | 13/11/2026 | El diálogo de importación rechaza años anteriores a 2000 (`App.java`), aunque Football-Data ofrece SP1 desde 1993/94. | Revisión de código: condición `inicio < 2000`. | Resuelta (23/11/2026): límite `PRIMER_ANIO_LALIGA = 1929`. |
| INC-04 | 13/11/2026 | No hay servidor MySQL instalado (solo Workbench y la MariaDB 10.4 de XAMPP). | `Get-Service`, puerto 3306 sin escucha. | Resuelta: MySQL Community Server 26.10 como servicio `MySQL2610`. |
| INC-05 | 13/11/2026 | Maven no está en el PATH de Windows (solo el integrado en IntelliJ). | `mvn -version` no encontrado. | Resuelta: Maven Wrapper (`mvnw.cmd`). `clean test` verificado. |
| INC-06 | 13/11/2026 | *Access denied for user 'laliga_app'@'localhost'*: el usuario se creó copiando el ejemplo con la clave de marcador `TU_CLAVE`, distinta de la guardada en `LALIGA_DB_PASSWORD`. | Conexión con `ConexionMySql`. | Resuelta: `ALTER USER` con la clave real. Verificado: conecta con la variable de Windows y `TU_CLAVE` es rechazada. La aplicación abre sin errores y lee las 5 temporadas. Lección para el manual: avisar de sustituir el marcador. |
| INC-08 | 23/11/2026 | Las fechas con año de dos cifras se leían en el siglo equivocado: `02/09/95` → 2095, porque el patrón `uu` de Java siempre supone 20xx. Habría guardado los partidos de los 90 con fecha del futuro. | Detectada por la prueba `aceptaColumnasSinNombre` (esperaba 1995, obtuvo 2095). | Resuelta (23/11/2026): `appendValueReduced(YEAR, 2, 2, 1950)` → 50-99 = 19xx, 00-49 = 20xx. |
| INC-09 | 25/11/2026 | El Villarreal aparece como dos equipos: en el CSV de 1998/99 Football-Data lo escribe "Villareal" (38 partidos) y en el resto "Villarreal". Su histórico queda partido en dos. No afecta a las predicciones (solo usan las dos últimas temporadas). | Consulta de la tabla `equipos` y `grep` en `data/SP1_*.csv`. | Resuelta (30/11/2026): `CsvPartidosParser.corregirNombre` corrige el nombre al importar (prueba `corrigeElNombreMalEscritoDelVillarreal`) y `sql/unificar_villarreal.sql` unificó los datos ya guardados: 38 partidos pasados al equipo correcto, MySQL pasa de 49 a 48 equipos y mantiene los 12.833 partidos. |
| INC-10 | 25/11/2026 | El calendario de Football-Data (`fixtures.csv`) sigue mostrando la jornada del 20-23/11 cuando ya se ha jugado: tarda unos días en publicar la siguiente. La aplicación enseñaba como "próxima jornada" partidos ya jugados. | Captura de la pantalla Próxima jornada y `grep SP1 data/fixtures.csv`. | Resuelta: si un partido del calendario ya tiene resultado, la tarjeta enseña el resultado real y si se acertó. Ampliada el 30/11/2026: el `fixtures.csv` descargado ese día solo traía la jornada 14. Cuando la jornada del CSV está jugada entera, `ClienteApiCalendario` pide la siguiente a la API REST de football-data.org. Probado con la API real el 30/11/2026: devuelve la jornada 15 completa (4–7/12) con los 20 equipos traducidos. La primera versión elegía la jornada pendiente más baja y habría enseñado solo un partido aplazado (Rayo–Athletic, jornada 8); se corrigió eligiendo la primera jornada con más de la mitad de partidos pendientes (prueba `unPartidoAplazadoSueltoNoCuentaComoJornada`). |
| INC-12 | 30/11/2026 | Partidos adelantados o aplazados en la jornada equivocada. El 2/12/2026 se juegan dos partidos de la jornada 23 (Real Sociedad–Real Madrid y Barcelona–Atlético, por la Supercopa): Próxima jornada no los enseñaba y Partidos los habría puesto en la jornada 15, descolocando a 4 equipos hasta la 23. Al comparar con la jornada oficial, 12 de los 138 partidos ya jugados de 2026/27 estaban en una jornada distinta (por ejemplo Levante–Athletic del 21/10: calculada 9, oficial 6). | API de football-data.org (`status=SCHEDULED,TIMED` y temporada completa) comparada con `JornadasService.agrupar`. | Resuelta (30/11/2026): Próxima jornada añade los partidos de otras jornadas que se juegan hasta el último día de la que toca, con su jornada en cada tarjeta. `ActualizacionService` guarda la jornada oficial en la columna `partidos.jornada` (138 partidos actualizados) y `JornadasService` la usa cuando existe. Pruebas `incluyeLosPartidosDeOtrasJornadasQueSeJueganEsaSemana`, `leeLaJornadaOficialDeCadaPartidoDeLaTemporada`, `conLaJornadaOficialElAplazadoVuelveASuJornada` y `unAdelantadoNoDescolocaLasJornadasSiguientes`. Comprobado en la pantalla Partidos (jornada 6 con sus 10 partidos). Solo para la temporada en curso. |
| INC-11 | 30/11/2026 | En 1993/94 y 1994/95 la victoria valía 2 puntos (los 3 puntos llegaron en 1995/96), pero la aplicación cuenta 3 en todas las temporadas: el Albacete 1993/94 sale con 45 puntos en vez de 35 (10 V, 15 E). Afecta a Clasificación y a Equipos de esas dos temporadas. | Pantalla Equipos, temporada 1993/94; con el CSV real salía Barcelona 81 y Deportivo 78. | Resuelta (30/11/2026): `ClasificacionService.puntosVictoria(fecha)` da 2 puntos a los partidos anteriores al 1/7/1995 y 3 a los posteriores; lo usan la clasificación y la pantalla Equipos. Con los CSV reales: 1993/94 Barcelona 56 y Deportivo 56 (el empate histórico del título), 1994/95 Real Madrid 55; 1995/96 y 2024/25 no cambian. Prueba `antesDe1995LaVictoriaValiaDosPuntos`. |
| INC-07 | 13/11/2026 | La clasificación calculada de 2024/25 coincide en puntos y goles con la oficial, pero ordena distinto 4 grupos de equipos empatados a puntos (Osasuna/Rayo, Valencia/Real Sociedad, Getafe/Alavés/Espanyol, Sevilla/Girona), porque no aplica el desempate oficial por enfrentamientos directos. | `ClasificacionService` sobre los 380 partidos importados de 2024/25. | Resuelta (30/11/2026): desempate del artículo 201 del Reglamento General de la RFEF (puntos y diferencia de goles entre los empatados, luego diferencia y goles a favor generales). Con el CSV real de 2024/25 los 20 puestos coinciden con la clasificación final oficial. Pruebas `desempataPorEnfrentamientosDirectos` y `sinIdaYVueltaDesempataPorDiferenciaDeGoles`. Sin aplicar: juego limpio y partido de desempate. |

## Comprobaciones correctas (13/11/2026)

- `mvn clean test` en Windows 11 + JDK 21: 3 pruebas, 0 fallos. Tras comentar el código y añadir `PartidoHistoricoTest`: 5 pruebas, 0 fallos, y mismos resultados con los CSV reales.
- `mvn javafx:run`: la ventana se abre y, sin `LALIGA_DB_USER`, muestra un aviso de error comprensible.
- Parser con CSV reales: 2000/01, 2010/11, 2024/25 y 2025/26 → 380 partidos y 20 equipos cada una; 2026/27 → 119 partidos jugados (hasta el 08/11/2026).
- 2000/01 no contiene córners: los 380 partidos quedan con `NULL` (se mostrará N/D), no con 0.

## Prueba de integración con MySQL 26.10 (13/11/2026)

Realizada con el mismo código que usa la aplicación (`CsvPartidosParser` + `PartidosRepository`), conectando como `laliga_app`.

- Esquema: 4 tablas, 5 claves foráneas, 3 restricciones CHECK, índices únicos y `utf8mb4_unicode_ci`.
- Permisos de `laliga_app`: solo `SELECT, INSERT, UPDATE, DELETE` sobre `laliga_dam`.
- Primera importación:

| Temporada | Partidos | Equipos | Goles | Sin córners | Primera fecha | Última fecha |
|---|---:|---:|---:|---:|---|---|
| 2000/01 | 380 | 20 | 1095 | 380 | 09/09/2000 | 17/06/2001 |
| 2010/11 | 380 | 20 | 1042 | 0 | 28/08/2010 | 21/05/2011 |
| 2024/25 | 380 | 20 | 995 | 0 | 15/08/2024 | 25/05/2025 |
| 2025/26 | 380 | 20 | 1024 | 0 | 15/08/2025 | 24/05/2026 |
| 2026/27 | 119 | 20 | 344 | 0 | 15/08/2026 | 08/11/2026 |

- 1995/96 no se importa (INC-02).
- **Reimportación de los mismos archivos:** se mantienen 1.639 partidos y 31 equipos → no hay duplicados.
- Clasificación 2024/25: puntos, victorias, empates, derrotas y goles de los 20 equipos coinciden con la oficial
  (Barcelona 88, Real Madrid 84, Atlético 76…). Diferencias solo en el orden de empatados (INC-07).
- Los nombres de Football-Data son abreviados (`Ath Madrid`, `Espanol`, `Sociedad`, `Sp Gijon`…): conviene
  un nombre para mostrar en la interfaz.

## Importación completa 1993/94 – 2026/27 (23/11/2026)

Los 34 CSV de football-data.co.uk importados con `CsvPartidosParser` + `PartidosRepository`:

- **34 temporadas, 49 equipos, 12.823 partidos** (COUNT real en MySQL).
- 1995/96 y 1996/97 tienen 462 partidos (liga de 22 equipos) y el resto 380, como en la realidad.
- Las fechas de cada temporada son coherentes (1995/96: 02/09/1995 – 26/05/1996; 2019/20 termina el 19/07/2020 por la COVID).
- 2026/27: 119 partidos jugados hasta el 08/11/2026.
- 6 pruebas JUnit, 0 fallos.

