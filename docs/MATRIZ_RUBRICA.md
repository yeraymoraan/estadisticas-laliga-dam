# Matriz de cumplimiento de la rúbrica

Fuente: `Rubrica Definitiva Proyecto Fin de Ciclo DAM-5.xlsx` (facilitada por el centro; versión completa recibida
el 02/12/2026). Estado a 04/12/2026.
Estado: ✅ cumplido y verificado · 🟡 parcial · ❌ pendiente.

> Los pesos suman 100 %: memoria técnica 10 %, producto software 60 % y defensa oral 30 %. En la primera versión del
> Excel parecía que faltaban dos criterios (13 %), pero no era así: la columna «Criterio» numera los epígrafes desde el 3
> y los pesos de los criterios 1.1, 3.2 y 3.3 eran otros. Con la rúbrica completa ya no hay que preguntarlo al tutor.

## Criterios y estado

| Código | Criterio | RA | Peso | Estado | Evidencia | Qué falta para el 10 | Prioridad |
|---|---|---|---:|---|---|---|---|
| 1.1 | Manual de despliegue/entorno y manual de usuario detallado | RA3 | 10 % | ✅ | `docs/manuales/MANUAL_INSTALACION.md` y `MANUAL_USUARIO.md` (anexos A y B de la memoria) con 12 capturas reales: MySQL Workbench con `schema.sql` ejecutado y las sentencias del usuario (03/12/2026), ZIP descomprimido, aviso sin configuración y las cinco pantallas del ejecutable (02/12/2026). Prueba beta (04/12/2026): otra persona lo siguió en otro ordenador con Windows 11 y la aplicación funcionó; se añadieron el aviso de Workbench y `crear_usuario.sql` | Nada: el 10 pide «capturas y pasos claros para reproducir el sistema sin dudas» y se ha comprobado con la prueba beta | Hecho |
| 2.1 | Equilibrio entre estabilidad y reto técnico / requisitos | RA1 | 15 % | ✅ | Cinco pantallas terminadas; descarga automática de 34 temporadas (12.843 partidos); predicción con Poisson validada con backtesting en 5 temporadas; simulación de Monte Carlo (10.000 temporadas); API REST; ejecutable con Java incluido. 30 incidencias: 29 resueltas y 1 parcial (INC-17) | Que no falle nada en la demostración. INC-17 (jornada oficial solo desde la 2023/24) está documentada como limitación del plan gratuito | Muy alta |
| 2.2 | Patrones de diseño (MVC/capas), modularidad, legibilidad y comentarios técnicos | RA2 | 15 % | ✅ | Capas `ui` → `service` → `repository` → MySQL, más `importer` y `model` (diagrama de arquitectura). Cada pantalla en su clase `Vista…`; `App` hace de controlador. Javadoc y comentarios en español del porqué | `App` usa el repositorio directamente al cargar los datos (excepción indicada en el diagrama): saber justificarlo | Alta |
| 2.3 | Modelo de BD normalizado, consultas seguras y gestión de APIs REST | RA2 | 10 % | ✅ | Esquema verificado en MySQL 26.10 (PK, 5 FK, 3 CHECK, UNIQUE); solo `PreparedStatement`; usuario con permisos mínimos; reimportación sin duplicados; API REST de football-data.org (`ClienteApiCalendario`: cabecera `X-Auth-Token`, JSON, códigos 403/429, clave fuera del código), probada con la API real; diagrama E-R en la memoria | Saber explicar que la tabla `participantes` se rellena pero no se consulta (limitación anotada en `docs/DIAGRAMAS.md`) | Media |
| 2.4 | Repositorio Git con historial limpio y ramas, paquete ejecutable/instalador | RA3 | 10 % | ✅ | Más de 100 commits; ramas `feat/`, `fix/` y `docs/` fusionadas con `--no-ff`; PR #1 y #2; commits convencionales; GitHub Actions en verde; ejecutable para Windows con jpackage (`LaLigaStats.exe` con Java incluido, ZIP de 65 MB), probado en este equipo y en otro con Windows 11 (prueba beta del 04/12/2026) | Tres commits no siguen el formato convencional («Initial commit», uno del 13/11 y «últimas modificaciones» del 04/12); no se reescriben | Media |
| 2.5 | Interfaz responsiva, usabilidad y accesibilidad (UI/UX) | RA2 | 5 % | ✅ | Menú lateral, hoja de estilos, escudos, ficha de equipo con gráfico, botón Volver; columnas que se reparten el ancho; contraste WCAG 2.1 AA medido en las 17 parejas de colores y corregido (INC-23); navegación con teclado revisada: foco visible (INC-24) y flechas en el menú (INC-25); ventana a su tamaño mínimo sin controles cortados (INC-26); columna de la jornada solo cuando hace falta (INC-27); pantallas sin textos repetidos y barra de desplazamiento visible en las tablas (INC-28); medias de Equipos en columnas a favor / en contra (INC-29); apartado «Uso con el teclado» en el manual de usuario | El 10 habla de móvil/tablet/escritorio: es una aplicación de escritorio, así que hay que justificarlo y enseñar que se adapta al tamaño de la ventana. A 1000 px algunas columnas de Partidos y Simulación se abrevian con «…» (anotado en INC-26) | Media |
| 2.6 | Batería de pruebas, testing y evidencias documentadas | RA4 | 5 % | ✅ | 73 pruebas JUnit en 18 clases (04/12/2026) ejecutadas en GitHub Actions; matriz de 18 casos de prueba con su evidencia en la memoria (también sin MySQL y sin internet); backtesting de 5 temporadas; validación de la simulación; 30 incidencias con su evidencia; tabla de pruebas en la memoria; capturas reales en los manuales; prueba beta en otro ordenador (04/12/2026) | Nada | Hecho |
| 3.1 | Estructura, control del tiempo y material audiovisual de apoyo | RA4 | 5 % | ❌ | — | Presentación con poco texto y ensayo cronometrado. Preguntar al tutor cuánto dura la exposición | Final |
| 3.2 | Ejecución del software en vivo y solvencia ante imprevistos | RA4 | 5 % | ❌ | — | Guion de la demostración que recorra las cinco pantallas, datos ya descargados y plan B si fallan MySQL o internet | Final |
| 3.3 | Defensa razonada de decisiones técnicas, arquitectura y código | RA4 | **20 %** | ❌ | — | Es el criterio que más pesa. Ensayar preguntas y explicar cada clase sin ayuda (también es la condición 3 de cero automático) | Muy alta |

## Condiciones que suponen un cero automático

1. Plagio total o parcial **no referenciado** → se citan las fuentes de datos, las herramientas y la IA en la memoria.
2. Falta de correspondencia con el anteproyecto aprobado → la ampliación está documentada (mensaje del tutor que pide
   "alguna ventana donde se pueda simular cómo terminará la liga" y documento de cambios del 16/10/2026).
3. **No poder demostrar la autoría o no saber explicar fragmentos generados con IA** → el alumno debe entender
   y poder explicar cada clase. Por eso el código se escribe sencillo y comentado, y se repasa tras cada cambio.

## Penalizaciones

- Formato de la memoria (no usar la plantilla, cabeceras, paginación, índice general o de figuras/tablas con leyendas
  normalizadas): −0,25 por cada elemento, hasta −1 o −1,5 puntos. La memoria usa la plantilla y tiene cabecera, pie con
  número de página, índice general e índices de figuras y de tablas con sus títulos.
- Ortografía y redacción: **−0,5 por cada falta de ortografía o acentuación**, hasta −3 puntos. El corrector de Word
  no marca faltas en español en la memoria (02/12/2026); falta la lectura completa del alumno.

## Plantilla de la memoria (`Plantilla Proyectos desarrollo DAM.docx`)

Apartados: licencia (CC BY-SA 3.0 ES) · resumen (máx. 1 página) · índice de contenido · índice de figuras ·
objetivos · estudios (presentación, conceptos básicos) · necesidades del sector productivo · diseño del proyecto
(requisitos, diseño del sistema: datos, arquitectura, interfaz, componentes y despliegue; implementación; pruebas
de unidad, integración, alfa y beta) · planificación · procedimientos de control y evaluación · referencias · anexos.

Estilo: formas impersonales ("se instala", no "instalamos"), sin voz pasiva, párrafos cortos, viñetas, título al pie
en figuras y tablas, PDF. Entrega en una carpeta comprimida con el nombre `CICLO-CURSO-TITULO DEL PROYECTO`.

## Requisitos funcionales de la primera entrega (16/10/2026)

| RF | Descripción | Estado | Observación |
|---|---|---|---|
| RF-01 | CRUD de equipos | Descartado | Decisión del 30/11/2026: la aplicación solo trabaja con datos reales descargados; los equipos se crean al importar |
| RF-02 | Registrar, editar y eliminar partidos con validaciones | Descartado | Misma decisión. Las validaciones siguen en `PartidoHistorico` y en las restricciones de SQL |
| RF-03 | Filtrar por equipo, fecha y local/visitante | ✅ | Pantalla Partidos: equipo, casa/fuera y fechas desde/hasta, combinables. Lógica en `FiltroPartidos` con 4 pruebas JUnit; probado con datos reales |
| RF-04 | Estadísticas calculadas | ✅ | Pantalla Equipos: balance, racha, gráfico de puntos y medias en casa, fuera y total con el número de partidos con dato (N/D si no hay). `EstadisticasEquipoService` con 5 pruebas |
| RF-05 | Liga con partidos finalizados y pendientes | ✅ | La temporada en curso real cumple este papel: partidos jugados de Football-Data y pendientes del calendario |
| RF-06 | Simular pendientes y calcular clasificación | ✅ | Pantalla Simulación: Monte Carlo con 10.000 temporadas (`SimulacionService`, 6 pruebas). Validada con 2025/26 (`docs/SIMULACION.md`) |

## Preguntas para el tutor

Ya no hace falta preguntarlas: los criterios 1 y 2 no existen (rúbrica completa del 02/12); la rúbrica acepta «paquete
ejecutable/instalador» (se entrega un ZIP con el ejecutable) y habla de «gestión de APIs REST» (se consume la de
football-data.org); el cambio a IntelliJ y el modelo de Poisson + Monte Carlo se explican en la memoria y estaban en la
propuesta modificada del 16/10.

Pendientes:

1. ¿Cuánto dura la exposición?
2. ¿Dónde y cómo se sube la carpeta comprimida de la entrega?
