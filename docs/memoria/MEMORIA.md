# Objetivos

El objetivo general del proyecto es crear una aplicación de escritorio que guarde el histórico de la Primera División española, enseñe sus estadísticas de forma clara y ayude a prever qué puede pasar en los próximos partidos y al final de la temporada.

Los objetivos concretos son los que se entregaron por escrito al tutor el 16 de octubre de 2026, en el documento de cambios de la propuesta:

1. Guardar en MySQL muchas temporadas de LaLiga importadas desde archivos CSV, sin tener que meter cada partido a mano.
2. Consultar por temporada o por equipo los partidos, la clasificación y las estadísticas: goles, remates, córners y tarjetas.
3. Predecir los partidos de la próxima jornada: probabilidad de 1, X y 2 y estimación de goles, córners y tarjetas.
4. Simular los partidos que faltan para estimar la clasificación final, los puntos y la diferencia de goles.
5. Tratar bien los datos que faltan: si una estadística no existe, mostrar «no disponible» y nunca un 0.
6. Presentar las predicciones como estimaciones, no como resultados seguros.

Además, como proyecto del ciclo, la aplicación tenía que estar bien organizada por capas, tener pruebas automáticas, usar Git con ramas y poder instalarse en otro ordenador.

En el apartado de control y evaluación se revisa qué objetivos se han cumplido.

# Estudio(s)

## Presentación

LaLiga Stats nace de una pregunta sencilla de aficionado: ¿se puede saber, con los partidos ya jugados, quién tiene más opciones de ganar el próximo partido o la liga?

La propuesta inicial era más pequeña: introducir a mano equipos y partidos y calcular sus medias. Al empezar a trabajar se vio que existían datos reales y gratuitos de todas las temporadas desde la 1993/94, así que se cambió el enfoque. El 16 de octubre de 2026 se entregó al tutor un documento con los cambios: importar el histórico real, añadir predicciones y simular el final de la liga. El tutor había pedido expresamente «alguna ventana donde se pueda simular cómo terminará la liga».

Por la misma razón, el 30 de noviembre de 2026 se descartó el alta, la edición y el borrado manual de equipos y partidos (los requisitos RF-01 y RF-02 de la primera entrega): los datos vienen de fuentes públicas y se actualizan solos, y cambiarlos a mano les quitaría fiabilidad.

## Conceptos básicos

- **Football-Data.co.uk:** web que publica gratis un archivo CSV por temporada con los resultados y las estadísticas de cada partido. La aplicación lo usa desde la temporada 1993/94.
- **API REST:** forma de pedir datos a un servidor por internet con peticiones HTTP; el servidor responde en formato JSON. La aplicación usa la API de football-data.org, que pide una clave personal en la cabecera `X-Auth-Token` y permite 10 peticiones por minuto en el plan gratuito.
- **Distribución de Poisson:** fórmula de probabilidad para contar sucesos que pasan de vez en cuando en un tiempo fijo, como los goles de un equipo en 90 minutos. Solo necesita la media esperada (λ): P(k goles) = e^(−λ) · λ^k / k!
- **Fuerza de ataque y de defensa:** comparan lo que marca y lo que recibe un equipo con lo que marca y recibe un equipo medio de la liga, en casa y fuera por separado. Con ellas se calcula la λ de cada equipo en cada partido.
- **Método de Monte Carlo:** repetir muchas veces un experimento al azar y contar los resultados. Aquí se juega 10.000 veces el resto de la temporada; si un equipo es campeón en 8.000, su probabilidad es del 80 %.
- **Backtesting:** probar el modelo con temporadas pasadas, prediciendo cada partido solo con lo que se sabía antes de jugarlo, y comparar con lo que pasó.
- **Brier score:** medida del error de una predicción con probabilidades. Es la media de (probabilidad dada − resultado real)² sumada en 1, X y 2; cuanto más bajo, mejor.
- **Fuga de información:** error típico de los modelos de predicción, que consiste en usar sin querer datos posteriores al partido que se predice. La aplicación lo evita usando solo partidos anteriores a cada fecha.
- **N/D (no disponible):** en la base de datos se guarda como `NULL`. No es lo mismo que 0: un partido de 1995 sin córners registrados no tuvo «0 córners».

# Necesidades del sector productivo y de la organización de la empresa

[[INCLUIR ../NECESIDADES_SECTOR.md]]

# Diseño del proyecto

**Realidad local y prácticas.** Las empresas del sector citadas en el apartado anterior (LaLiga Tech, Driblab) están en Madrid. No se ha hecho un estudio de empresas de la zona de Ciudad Rodrigo.

Las prácticas del ciclo (formación en empresa) se están terminando en **Lunalia Tech**, una empresa que trabaja en la provincia de Salamanca. En ellas se ha desarrollado una aplicación de fichaje para la propia empresa (Python y MySQL) y la primera versión de AgroApp, una aplicación para agricultores (Python y PostgreSQL). También se han instalado y configurado datáfonos en comercios de Salamanca, Béjar, La Alberca y otros pueblos, y se asistió con la empresa al congreso Horizonte Rural 5.0 sobre la digitalización del medio rural (Béjar, 25 de noviembre de 2026). Los clientes con los que se ha trabajado son pequeños comercios y el sector agrícola, muy distintos de los de las empresas de datos deportivos.

**Metodología.** Se ha seguido un desarrollo **incremental por funcionalidades**, parecido a las metodologías ágiles pero adaptado a un proyecto de una sola persona:

- Cada funcionalidad se hace en su propia rama de Git (`feat/…`, `fix/…` o `docs/…`).
- En cada rama se pasa por las cuatro fases: análisis de lo que hace falta, diseño, implementación y pruebas.
- Cuando las pruebas pasan, la rama se fusiona en `main` con `git merge --no-ff`, así queda en el historial qué commits forman cada funcionalidad. La rama `main` siempre está estable.
- Antes de corregir un fallo se reproduce y se apunta en el registro de incidencias.

Se eligió esta forma de trabajo porque el alcance cambió durante el proyecto (propuesta del 16 de octubre, descarte del CRUD) y había que poder añadir o quitar funcionalidades sin romper lo que ya funcionaba.

En las prácticas se ha trabajado de forma parecida: Git para seguir los cambios, una primera versión que se puede enseñar (MVP) y que después se amplía, y revisiones con el jefe y los compañeros para mejorar la facilidad de uso.

## Definición o análisis de sistemas o de requisitos

### Objetivos del sistema

Los objetivos del sistema son los del primer apartado: guardar el histórico, consultarlo, predecir la próxima jornada y simular el final de la liga.

### Requisitos de información

La aplicación guarda cuatro tipos de datos:

- **Temporadas:** año de inicio (por ejemplo, 2026) y nombre (2026/27).
- **Equipos:** nombre del equipo tal como lo escribe Football-Data.
- **Participantes:** qué equipos jugaron en Primera cada temporada.
- **Partidos:** temporada, jornada oficial (si se conoce), fecha, equipo local y visitante, goles de cada uno y estadísticas de cada equipo (remates, remates a puerta, córners, tarjetas amarillas y rojas, faltas). Las estadísticas pueden faltar y entonces se guardan como `NULL`.

Además, fuera de la base de datos, la carpeta `data` guarda los archivos descargados (CSV, calendario, datos de los clubes en JSON y escudos), que no se suben a GitHub.

### Requisitos funcionales

Para especificarlos se usan los casos de uso (figura 1).

![Diagrama de casos de uso de LaLiga Stats](../diagramas/casos_de_uso.png)

| Código | Requisito | Caso de uso | Estado |
|---|---|---|---|
| RF-01 | Alta, edición y borrado de equipos | — | Descartado: solo datos reales |
| RF-02 | Alta, edición y borrado de partidos | — | Descartado: solo datos reales |
| RF-03 | Filtrar partidos por equipo, campo (casa o fuera) y fechas | CU-05 | Terminado |
| RF-04 | Estadísticas de un equipo, con el número de partidos de cada media | CU-06 | Terminado |
| RF-05 | Liga con partidos jugados y pendientes | CU-02, CU-03 | Terminado (temporada real 2026/27) |
| RF-06 | Simular los partidos pendientes y la clasificación final | CU-03 | Terminado |
| RF-07 | Predecir los partidos de la próxima jornada | CU-02 | Terminado |
| RF-08 | Actualizar los datos solos al abrir la aplicación | CU-01 | Terminado |
| RF-09 | Clasificación con los desempates del reglamento | CU-04 | Terminado |
| RF-10 | Elegir temporada y volver a la pantalla anterior | CU-07, CU-08 | Terminado |

Tabla: Requisitos funcionales y su estado

### Requisitos no funcionales

| Tipo | Requisito |
|---|---|
| Seguridad | Ninguna contraseña ni clave está en el código: se leen de variables de entorno o de `laliga.properties`, que no se sube a GitHub. La aplicación entra en MySQL con un usuario que solo puede leer y escribir datos (mínimo privilegio). Todas las consultas usan `PreparedStatement`, que evita la inyección SQL |
| Fiabilidad | Un dato que no existe se guarda como `NULL` y se muestra «N/D». Reimportar un CSV no duplica partidos |
| Rendimiento | Las descargas y los cálculos se hacen en otro hilo para que la ventana no se congele. 10.000 simulaciones tardan unos 0,2 segundos |
| Usabilidad | Menú lateral, botón Volver, escudos en todas las pantallas y tablas con títulos claros (por ejemplo, FAVOR y CONTRA en las medias) |
| Accesibilidad | Los colores de texto cumplen el contraste mínimo de WCAG 2.1 nivel AA (4,5:1), medido en todas las parejas de texto y fondo de la hoja de estilos (INC-23). Se puede usar con el teclado y se ve qué control tiene el foco (INC-24 e INC-25). Con la ventana en su tamaño mínimo ningún botón se corta (INC-26) |
| Portabilidad | Java funciona en cualquier sistema; para Windows hay un ejecutable que lleva su propio Java |
| Mantenimiento | Código separado por capas, comentado en español y con pruebas automáticas que se ejecutan en GitHub Actions |
| Legal | Los archivos descargados de terceros (CSV y escudos) no se redistribuyen en el repositorio |
| Plazo | Entrega el 4 de diciembre de 2026 |

Tabla: Requisitos no funcionales

## Diseño del sistema

Se buscaron alternativas antes de decidir cada parte:

- **Datos:** introducir los partidos a mano (propuesta inicial) o importarlos de una fuente. Se eligió importarlos de Football-Data.co.uk porque es gratis, tiene todas las temporadas desde la 1993/94 y el mismo formato en todas.
- **Próxima jornada:** deducir los partidos que faltan o pedirlos a una API. Se usa el calendario CSV de Football-Data.co.uk y, si hay clave, la API de football-data.org, que da además la jornada oficial y los partidos adelantados o aplazados.
- **Predicción:** una inteligencia artificial «de caja negra» o un modelo estadístico. Se eligió el modelo de Poisson porque se puede explicar paso a paso y comprobar con backtesting.

### Diseño de datos

La base de datos `laliga_dam` tiene cuatro tablas (figura 2). La relación muchos a muchos entre temporadas y equipos se resuelve con la tabla intermedia `participantes`, y cada partido tiene dos claves foráneas a `equipos`: el local y el visitante.

![Diagrama entidad-relación de la base de datos laliga_dam](../diagramas/entidad_relacion.png)

Restricciones que protegen los datos:

- `UNIQUE (temporada_id, equipo_local_id, equipo_visitante_id)`: cada equipo recibe a otro una sola vez por temporada; por eso reimportar no duplica.
- `CHECK (equipo_local_id <> equipo_visitante_id)`: un equipo no juega contra sí mismo.
- `CHECK` de los goles: o están los dos o ninguno.
- Las estadísticas y la jornada admiten `NULL`.

El esquema está en tercera forma normal: el nombre de cada equipo solo se guarda una vez. Limitación conocida: la tabla `participantes` se rellena al importar, pero la aplicación no la consulta, porque los equipos de cada temporada se sacan de sus partidos.

### Diseño de la arquitectura

El código está separado en capas (figura 3). Cada capa solo usa la de debajo:

- **ui (JavaFX):** las pantallas. `App` crea la ventana, el menú y el historial del botón Volver; cada `Vista…` dibuja una pantalla.
- **service:** la lógica: clasificación, jornadas, estadísticas, predicción, simulación y actualización. No sabe nada de JavaFX, así que se puede probar con JUnit sin abrir la ventana.
- **repository (JDBC):** el único sitio con SQL.
- **importer:** descarga los CSV y llama a la API REST.
- **model:** *records* (clases de datos que no se pueden modificar) que pasan de una capa a otra.

![Arquitectura por capas de LaLiga Stats](../diagramas/arquitectura.png)

Hay dos excepciones, marcadas con flechas punteadas: `App` lee los partidos directamente del repositorio para pasárselos a las vistas, y `ClubesService` lee del disco el archivo de los clubes.

### Diseño de la interfaz

La ventana tiene un menú a la izquierda con las cinco pantallas, el título de la pantalla y el botón Volver arriba, y el selector de temporada arriba a la derecha. Se usan tarjetas blancas sobre un fondo gris claro, un color morado para lo seleccionado y los colores de cada zona de la clasificación (Champions, Europa League, Conference League y descenso).

Decisiones de la interfaz:

- Las descargas y los cálculos van en otro hilo, y mientras tanto la pantalla dice qué está haciendo.
- Las explicaciones de cada pantalla están en el manual de usuario; en la pantalla solo queda el aviso de Próxima jornada de que las predicciones son estimaciones.
- Los equipos salen con su escudo; si no hay escudo, con un círculo con sus iniciales.

Todas las pantallas, con sus capturas, se describen en el manual de usuario (anexo B).

### Diseño de componentes

| Paquete | Clases principales | Qué hacen |
|---|---|---|
| importer | `ClienteFootballData`, `CsvPartidosParser`, `CsvCalendarioParser`, `ClienteApiCalendario` | Descargan y leen los CSV y el JSON de la API, y traducen los nombres de los equipos |
| repository | `PartidosRepository`, `ConexionMySql` | Guardan y leen los partidos con `PreparedStatement`; leen la configuración de la conexión |
| service | `ActualizacionService` | Decide qué temporadas descargar y guarda la jornada oficial |
| service | `ClasificacionService`, `JornadasService`, `FiltroPartidos`, `EstadisticasEquipoService` | Clasificación con desempates, jornadas, filtros y medias de cada equipo |
| service | `ModeloPoisson`, `MediasEquipos`, `PrediccionService`, `BacktestingService` | Predicción de cada partido y medida de su fiabilidad |
| service | `SimulacionService` | Simulación de Monte Carlo |
| service | `ClubesService` | Escudos y datos de los clubes |
| ui | `App`, `VistaPrediccion`, `VistaSimulacion`, `VistaClasificacion`, `VistaPartidos`, `VistaEquipos`, `Tablas`, `Escudos` | Ventana, pantallas y piezas comunes |
| model | `PartidoHistorico`, `PartidoVista`, `PartidoPendiente`, `FichaClub`, `NombresEquipos` | Datos que pasan entre capas |

Tabla: Componentes de la aplicación por paquete

Algunas decisiones de componentes:

- La clasificación sigue el artículo 201 del Reglamento General de la RFEF: puntos y, si hay empate, enfrentamientos directos, diferencia de goles en esos partidos, diferencia general y goles a favor. Hasta la temporada 1994/95 la victoria valía 2 puntos.
- El modelo suma a cada equipo 5 partidos de un equipo medio («suavizado»), para que un recién ascendido no tenga una fuerza exagerada. El valor 5 se eligió probando con la temporada 2024/25. Por eso el 51,1 % de 2024/25 en el backtesting es algo optimista; en las otras temporadas no se ajustó nada.
- La simulación usa una semilla fija en el generador de números aleatorios, así con los mismos datos sale siempre el mismo resultado y las pruebas se pueden repetir.

### Diseño de despliegue

La aplicación se ejecuta en el ordenador del usuario y necesita:

- **MySQL** en el mismo ordenador, con la base de datos `laliga_dam` y el usuario `laliga_app`.
- **Internet** la primera vez, para descargar los datos de Football-Data.co.uk y de football-data.org.

Se entrega como una carpeta creada con `jpackage`, la herramienta del JDK que empaqueta una aplicación Java con su propio Java dentro. El script `empaquetar.ps1` compila, pasa las pruebas, junta las librerías y crea `LaLigaStats.exe` y un ZIP de unos 65 MB. No se hizo un instalador `.exe` porque `jpackage` necesita para eso otro programa (WiX Toolset). La instalación paso a paso, con el contenido de la carpeta, está en el anexo A.

## Implementación

### Técnicas y herramientas

| Herramienta | Versión | Para qué se usa |
|---|---|---|
| Java (JDK) | 21 | Lenguaje de la aplicación |
| JavaFX | 21.0.11 | Interfaz gráfica |
| Maven (con Maven Wrapper `mvnw.cmd`) | — | Compilar, gestionar librerías y pasar las pruebas sin instalar Maven |
| MySQL Community Server | 26.10 | Base de datos |
| MySQL Connector/J | 9.4.0 | Conexión JDBC con MySQL |
| Apache Commons CSV | 1.12.0 | Leer los CSV de Football-Data |
| org.json | 20240303 | Leer las respuestas JSON de la API |
| JUnit | 5.11.4 | Pruebas automáticas |
| IntelliJ IDEA | 2026.3 | Entorno de desarrollo |
| Git y GitHub | — | Control de versiones y repositorio |
| GitHub Actions | — | Pasar las pruebas en cada subida a GitHub |
| jpackage | JDK 21 | Crear el ejecutable de Windows |
| Mermaid | 10.9.1 | Diagramas escritos en texto |
| Claude Code (Anthropic) | — | Asistente de inteligencia artificial (ver más abajo) |

Tabla: Herramientas y librerías usadas

La propuesta decía que se usaría Eclipse. Se cambió a IntelliJ IDEA el 13 de noviembre de 2026; no afecta al lenguaje ni al proyecto, porque Maven funciona igual en los dos.

Técnicas que se han usado:

- `HttpClient` de Java para descargar los CSV y llamar a la API.
- `Task` de JavaFX y otros hilos para descargar y calcular sin congelar la ventana.
- JDBC con `PreparedStatement` y *try-with-resources*, que cierra las conexiones solo.
- *Records*, `enum`, colecciones y *streams* sencillos.

### Recursos necesarios

- Un ordenador con Windows 11, JDK 21, MySQL e IntelliJ IDEA.
- Conexión a internet para las descargas.
- Una clave gratuita de football-data.org (opcional).
- Todo el software usado es gratuito: el coste de licencias del proyecto es 0 €.

### Uso de inteligencia artificial

Durante el desarrollo se ha usado el asistente **Claude Code**, de Anthropic, como herramienta de apoyo para programar, resolver dudas sobre el código, buscar la causa de los fallos, redactar y revisar la documentación y preparar los commits.

El alumno ha decidido el alcance y las funcionalidades, ha revisado y probado cada cambio en la aplicación y ha pedido correcciones cuando algo no funcionaba. Los datos, las pruebas y las capturas de esta memoria son reales.

## Pruebas

### Plan y casos de prueba

Antes de programar (16 de octubre de 2026) se escribieron 8 casos de prueba sobre la importación y los datos; están en `docs/FUENTES_Y_PRUEBAS.md` con su resultado. Al crecer la aplicación se hizo esta matriz, con un caso por requisito y por cada situación de error importante. Cada caso indica la prueba automática, la incidencia o la captura que lo demuestra.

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

Tabla: Matriz de casos de prueba

### Pruebas de unidad

Hay **73 pruebas JUnit** en 18 clases. Todas pasan (4 de diciembre de 2026) y se ejecutan solas en GitHub Actions cada vez que se suben cambios a `main` o a una rama `feat/`, `fix/` o `docs/`.

| Clase de prueba | Pruebas | Qué comprueba |
|---|---|---|
| ClienteApiCalendarioTest | 9 | Lectura del JSON de la API, traducción de nombres, jornada oficial, partidos adelantados y hora de España |
| ModeloPoissonTest | 6 | Probabilidades y que no usa partidos del mismo día ni posteriores |
| SimulacionServiceTest | 6 | Con la misma semilla sale lo mismo, siempre hay un campeón y los goles al azar tienen la media esperada |
| ClasificacionServiceTest | 5 | Puntos (2 o 3 por victoria) y desempates del reglamento |
| EstadisticasEquipoServiceTest | 5 | Medias en casa y fuera, sin contar los `NULL` |
| FichaEquipoTest | 5 | Textos de la ficha de equipo |
| CsvPartidosParserTest | 4 | Lectura de CSV, columnas sin nombre, valores nulos y el nombre mal escrito del Villarreal |
| ActualizacionServiceTest | 4 | Qué temporadas hay que descargar |
| FiltroPartidosTest | 4 | Filtros por equipo, campo y fechas |
| JornadasServiceTest | 4 | Cálculo de las jornadas |
| PrediccionServiceTest | 4 | Cuándo se pide la próxima jornada a la API |
| Otras 7 clases | 17 | Conexión, nombres de equipos, validaciones, calendario, escudos, descargas (también sin internet) y backtesting |

Tabla: Pruebas de unidad por clase

### Pruebas de integración

Se probaron las piezas juntas con datos y servicios reales:

- Importación de todo el histórico en MySQL 26.10: 34 temporadas, 48 equipos y 12.843 partidos guardados (2 de diciembre de 2026); al volver a importar no se duplica ninguno.
- Llamadas reales a la API de football-data.org: jornada oficial de la temporada en curso y de las tres anteriores, próxima jornada y escudos.
- Clasificación calculada comparada con la oficial de 2024/25, que llevó a corregir los desempates (INC-07).

### Backtesting del modelo

Cada partido de cinco temporadas se predijo solo con los partidos anteriores a su fecha y se comparó con un modelo de referencia que da a todos los partidos los porcentajes de 1, X y 2 de los partidos anteriores, y por eso elige siempre la victoria local:

| Temporada | Partidos | Aciertos del modelo | Aciertos de la referencia | Brier del modelo | Brier de la referencia |
|---|---|---|---|---|---|
| 2022/23 | 380 | 51,6 % | 47,9 % | 0,6023 | 0,6374 |
| 2023/24 | 380 | 53,4 % | 43,9 % | 0,5787 | 0,6529 |
| 2024/25 | 380 | 51,1 % | 44,5 % | 0,5929 | 0,6488 |
| 2025/26 | 380 | 51,8 % | 48,9 % | 0,5833 | 0,6326 |
| 2026/27 (hasta el 8/11) | 119 | 52,1 % | 43,7 % | 0,5782 | 0,6543 |

Tabla: Backtesting del modelo de Poisson (23 de noviembre de 2026)

El modelo mejora a la referencia en todas las temporadas. Acertar algo más de la mitad es lo normal en fútbol, porque el empate es muy difícil de predecir.

La simulación se validó igual: desde el 1 de octubre de 2025, con 70 partidos jugados, ya daba al Barcelona, campeón real de 2025/26, un 80,9 % de probabilidad.

### Pruebas alfa y beta

- **Alfa:** el alumno ha usado la aplicación real (desde IntelliJ y desde el ejecutable) en cada funcionalidad, con capturas. Así se encontraron muchas de las 30 incidencias registradas, por ejemplo la columna de la jornada cortada (INC-21), la próxima jornada con solo dos partidos (INC-22) o el foco del teclado que no se veía (INC-24).
- **Beta:** hecha el 4 de diciembre de 2026. Otra persona instaló la aplicación en un ordenador con Windows 11 siguiendo solo el manual de instalación, y la aplicación se abrió y funcionó correctamente. Encontró dos cosas que se han mejorado en el manual: el aviso de MySQL Workbench con MySQL 26.10, que no estaba explicado, y que las sentencias del usuario había que escribirlas a mano (ahora van en el archivo `crear_usuario.sql`).

# Planificación del desarrollo y puesta en marcha del proyecto

Las fechas y la duración salen del historial de Git (más de 100 commits en `main`). La duración cuenta los días con commits; el trabajo sin commits no queda registrado.

| Fase | Fechas y duración | Tareas | Recursos | Hito |
|---|---|---|---|---|
| Inicio | 16/10/2026 (1 día) | Propuesta modificada, esquema SQL, primer lector CSV, repositorio y primera interfaz | Maven, MySQL, Commons CSV, JavaFX, JUnit y GitHub Actions; aprobación del tutor | Pull request #1 |
| Entorno | 13/11/2026 (1 día) | IntelliJ, Maven Wrapper, instalación de MySQL 26.10, importación real y primeras incidencias | IntelliJ IDEA, Maven Wrapper y MySQL 26.10 | Pull request #2 |
| Datos y predicción | 23/11/2026 (1 día) | Importador de todo el histórico y modelo de Poisson con backtesting | CSV de Football-Data, MySQL y JUnit | Ramas `fix/importador-historico` y `feat/prediccion-poisson` |
| Simulación e interfaz | 25/11/2026 (1 día) | Simulación de Monte Carlo, actualización automática, configuración por archivo e interfaz nueva | JavaFX y JUnit | Cinco ramas fusionadas |
| Funcionalidades finales | 30/11/2026 (1 día) | Filtros, estadísticas de equipo, escudos, API de calendario, jornada oficial, desempates y ejecutable | API de football-data.org y jpackage | Nueve ramas fusionadas |
| Correcciones | 01/12 a 04/12/2026 (4 días) | Escudos históricos, partidos adelantados, datos de temporadas pasadas, botón Volver, columna de la jornada, textos repetidos, tablas de Equipos y mejoras del manual tras la prueba beta | JUnit, GitHub Actions y una persona para la prueba beta | Última funcionalidad: botón Volver |
| Documentación | 02/12 a 04/12/2026 (3 días) | Diagramas, manuales, necesidades del sector y memoria | Mermaid, Word y capturas de la aplicación | Entrega el 4/12 |
| Defensa | 05/12 a 11/12/2026 (7 días, previstos) | Presentación, guion de la demostración y ensayo | La aplicación con los datos ya descargados | Defensa el 10 u 11/12 |

Tabla: Planificación real del proyecto

**Recursos comunes.** El alumno, su ordenador con Windows 11 y el software de «Técnicas y herramientas».

Dependencias principales: la predicción necesitaba antes el histórico en MySQL, la simulación usa el modelo de predicción y el ejecutable se hizo cuando las pantallas estaban terminadas.

**Permisos y autorizaciones.** Cambios de alcance aprobados por el tutor (propuesta del 16 de octubre). La clave de football-data.org es personal y gratuita.

**Prevención de riesgos.** Los riesgos son los del trabajo con pantallas, descritos en el apartado de necesidades del sector. Para evitarlos: pausas, buena postura y la pantalla a la altura de los ojos.

**Valoración económica.** Todo el software y los datos usados son gratuitos y el ordenador es propio, así que el coste de licencias es 0 €. Para venderlo habría que revisar las condiciones de los proveedores de datos.

# Definición de procedimientos de control y evaluación de la ejecución de proyectos

## Cumplimiento de los objetivos

| Objetivo | Estado | Comentario |
|---|---|---|
| Histórico en MySQL sin introducir partidos a mano | Terminado | 34 temporadas y 12.843 partidos, actualizados solos |
| Consultas de partidos, clasificación y estadísticas | Terminado | Pantallas Clasificación, Partidos y Equipos |
| Predicción de la próxima jornada | Terminado | 1-X-2, marcador, goles, córners, tarjetas, remates y faltas |
| Simulación del final de la liga | Terminado | 10.000 temporadas simuladas |
| Datos ausentes como «N/D» | Terminado | Se guardan como `NULL` |
| Predicciones presentadas como estimaciones | Terminado | Aviso en Próxima jornada: «estimaciones estadísticas, no resultados seguros» |
| Jornada oficial de todas las temporadas | Parcial | Solo desde la 2023/24: el plan gratuito de la API no da las anteriores (INC-17) |
| CRUD de equipos y partidos | Descartado | Solo datos reales (30/11/2026) |
| Prueba en otro ordenador | Terminado | Prueba beta del 4/12/2026 en un ordenador con Windows 11 |

Tabla: Cumplimiento de los objetivos

## Indicadores de calidad

- Pruebas automáticas: 73, todas correctas.
- Backtesting: el modelo acierta entre el 51,1 % y el 53,4 %, y mejora a la referencia en aciertos y en Brier score en las cinco temporadas.
- Incidencias: 30 registradas; 29 resueltas y 1 parcial.
- Accesibilidad: las 17 parejas de colores de texto y fondo cumplen el contraste WCAG 2.1 AA, y el foco del teclado se ve al recorrer los controles con Tab.
- Historial: ramas por funcionalidad fusionadas con `--no-ff` y `main` siempre estable.

## Registro y solución de incidencias

Cada fallo sigue los mismos pasos:

1. Se reproduce en la aplicación o con un script, y se guarda la prueba (captura, archivo o consulta).
2. Se apunta en `docs/INCIDENCIAS.md` con un código (INC-01, INC-02…), la fecha, la descripción, cómo se reprodujo y el estado.
3. Se corrige en una rama `fix/…` y, si se puede, se añade una prueba JUnit que falla sin el arreglo.
4. Se comprueba en la aplicación y se cierra la incidencia indicando qué se ha comprobado.

| Código | Problema | Solución |
|---|---|---|
| INC-02 | El CSV real de 1995/96 no se podía leer (columnas vacías en la cabecera) | El lector acepta columnas sin nombre |
| INC-07 | La clasificación de 2024/25 ordenaba distinto que la oficial a equipos empatados | Desempates del artículo 201 del reglamento |
| INC-08 | Las fechas con año de dos cifras salían en el siglo equivocado (1995 → 2095) | Del 50 al 99 se leen como 19xx y del 00 al 49 como 20xx |
| INC-11 | En 1993/94 y 1994/95 la victoria valía 2 puntos, no 3 | Puntos según la fecha del partido |
| INC-14 e INC-22 | La próxima jornada no salía bien cuando había partidos adelantados | Se pide la jornada a la API cuando el calendario solo trae partidos sueltos o ya jugados |
| INC-17 | Partidos aplazados en la jornada equivocada en temporadas pasadas | Jornada oficial desde la 2023/24 (parcial) |

Tabla: Ejemplos de incidencias registradas

## Gestión de los cambios

- Los cambios de alcance se dejaron por escrito y se comunicaron al tutor: propuesta modificada del 16 de octubre y descarte del CRUD del 30 de noviembre.
- En el código, cada cambio va en su rama y no entra en `main` hasta que pasan las pruebas.
- El 1 de diciembre el tutor recomendó no añadir más funcionalidades. La última fue el botón Volver, que ya estaba en marcha; desde el 2 de diciembre solo se han corregido fallos, se han hecho ajustes de la interfaz que no añaden funciones (INC-27 a INC-29 y el texto del botón Volver) y se ha hecho la documentación.

## Participación de los usuarios

- El tutor revisó el avance y dio recomendaciones (simulación de la liga, manuales, diagramas, no añadir más funcionalidades).
- Otra persona hizo la prueba beta en su ordenador con el manual de instalación, y sus comentarios sirvieron para mejorar el manual.
- Para una versión futura se podría añadir una forma de recoger opiniones de los usuarios, por ejemplo un formulario.

## Conclusiones y líneas futuras

Se han cumplido los objetivos de la propuesta: la aplicación guarda y actualiza sola el histórico, enseña las estadísticas, predice la próxima jornada con un modelo que se ha comprobado con datos reales y simula el final de la liga. Lo más difícil no fue el modelo, sino los datos reales: formatos distintos según la temporada, nombres de equipos que cambian, partidos aplazados y calendarios que cambian a lo largo del día.

Mejoras posibles:

- Mejorar el modelo: dar más peso a los partidos recientes y corregir la frecuencia de los empates (modelo de Dixon y Coles).
- Tener la jornada oficial de todas las temporadas con otra fuente de datos.
- Un instalador completo con WiX Toolset y la base de datos creada desde la propia aplicación.
- Otras ligas, o versiones web y móvil usando las mismas capas de lógica.

# Referencias y bibliografía

Consultadas entre octubre y diciembre de 2026. Las referencias del apartado de necesidades del sector están numeradas en ese apartado.

**Datos**

- Football-Data.co.uk. *Spain Football Results and Betting Odds Data*. <https://www.football-data.co.uk/spainm.php>
- football-data.org. *API v4 documentation*. <https://www.football-data.org/documentation/quickstart>
- TheSportsDB. <https://www.thesportsdb.com>

**Tecnologías**

- OpenJFX. *JavaFX documentation*. <https://openjfx.io>
- Oracle. *Java SE 21 documentation* y *jpackage*. <https://docs.oracle.com/en/java/javase/21/>
- MySQL. *MySQL Reference Manual* y *Connector/J Developer Guide*. <https://dev.mysql.com/doc/>
- Apache Commons CSV. <https://commons.apache.org/proper/commons-csv/>
- JUnit 5 User Guide. <https://junit.org/junit5/docs/current/user-guide/>
- Mermaid. <https://mermaid.js.org>
- Anthropic. *Claude Code*. <https://www.anthropic.com/claude-code>

**Modelo y reglamento**

- Maher, M. J. (1982). Modelling association football scores. *Statistica Neerlandica*, 36(3), 109-118.
- Dixon, M. J. y Coles, S. G. (1997). Modelling association football scores and inefficiencies in the football betting market. *Applied Statistics*, 46(2), 265-280.
- Brier, G. W. (1950). Verification of forecasts expressed in terms of probability. *Monthly Weather Review*, 78(1), 1-3.
- Real Federación Española de Fútbol. *Reglamento General*, artículo 201 (desempates en la clasificación).

# Anexos

## Anexo A. Manual de instalación

[[INCLUIR ../manuales/MANUAL_INSTALACION.md 1]]

## Anexo B. Manual de usuario

[[INCLUIR ../manuales/MANUAL_USUARIO.md 1]]
