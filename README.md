# LaLiga Stats

Este es mi proyecto de 2º de DAM (IES Fray Diego Tadeo González, curso 2026-27). Es una aplicación de escritorio
para ver estadísticas de la Primera División española, predecir los partidos de la próxima jornada y simular cómo
puede terminar la liga.

Está hecha con **Java 21**, **JavaFX** para la interfaz y **MySQL** para guardar los datos.

## Qué se puede hacer con la aplicación

La aplicación tiene un menú a la izquierda con cinco pantallas. El botón **Volver**, junto al título, vuelve a
la pantalla y la temporada que se estaban viendo antes, como el "atrás" del navegador.

- **Próxima jornada**: sale una tarjeta por cada partido con la probabilidad de que gane el local, de empate y de
  que gane el visitante, el marcador más probable y los córners, tarjetas, remates y faltas que se esperan. Si el
  partido ya se ha jugado, también sale el resultado real y si he acertado o no.
- **Simulación**: juega 10.000 veces los partidos que quedan de la temporada y dice con cuántos puntos terminaría
  cada equipo y qué probabilidad tiene de quedar campeón, entrar en Champions o bajar a Segunda.
- **Clasificación**: la tabla de la temporada que elijas. En la temporada en curso salen con colores los puestos de
  Champions, Europa League, Conference League y descenso; en las pasadas no, porque el reparto de plazas era otro.
- **Partidos**: todos los partidos de una temporada, separados por jornadas (desde la 2023/24, la jornada oficial;
  antes, calculada con los partidos que lleva cada equipo), con sus estadísticas. Se pueden
  filtrar por equipo, por campo (solo en casa o solo fuera) y por fechas (desde / hasta); "Quitar filtros"
  vuelve a la vista por jornadas.
- **Equipos**: la ficha de un equipo en la temporada: escudo, año de fundación, estadio actual y colores (de los equipos
  que han estado en Primera desde la 2023/24), balance (puntos, victorias, empates, derrotas y sus últimos 5 resultados), un gráfico con los puntos
  acumulados partido a partido, sus medias por partido de goles, remates, córners, tarjetas y faltas en casa, fuera y
  en total (con cuántos partidos se ha calculado cada una) y la lista de sus partidos.

Los equipos salen con su escudo en todas las pantallas. Los escudos y los datos de los clubes se descargan de
football-data.org (hace falta la clave) y se guardan en `data/`, que no se sube a GitHub: son marcas de los clubes.
El plan gratuito solo da los equipos desde la 2023/24; los escudos de los 19 que bajaron antes (Logroñés, Compostela,
Zaragoza...) se descargan de [TheSportsDB](https://www.thesportsdb.com). De los clubes que desaparecieron (Logroñés,
Lleida, Mérida, Extremadura y Salamanca) solo existe el escudo del club que se fundó después, y la ficha lo avisa.
Si no se ha podido descargar un escudo, el equipo sale con un círculo con sus iniciales.

Si en Equipos se cambia a una temporada en la que el equipo elegido no jugó en Primera, la ficha lo dice
(«No jugó en Primera») en vez de cambiar de equipo.

Arriba se puede cambiar de temporada. Hay datos desde la 1993/94 hasta la actual.

## Qué hace falta para usarla

- **Java 21** (el JDK).
- **MySQL** con **MySQL Workbench**. Yo la he probado con MySQL 26.10.
- Un IDE: IntelliJ IDEA, Eclipse o NetBeans. No hace falta instalar Maven porque el proyecto ya lo trae (`mvnw.cmd`).
- **Internet la primera vez**, porque es cuando se descargan los datos.

## Cómo ponerla en marcha

1. **Crear la base de datos.** Abre MySQL Workbench, abre el archivo `sql/schema.sql` y ejecútalo con el rayo.
   Esto crea la base de datos `laliga_dam` con sus tablas.
2. **Crear el usuario de la aplicación.** En Workbench abre `sql/crear_usuario.sql` (o escribe esto) y ejecútalo,
   cambiando `TU_CLAVE` por la contraseña que quieras:
   ```sql
   CREATE USER 'laliga_app'@'localhost' IDENTIFIED BY 'TU_CLAVE';
   GRANT SELECT, INSERT, UPDATE, DELETE ON laliga_dam.* TO 'laliga_app'@'localhost';
   ```
   Ojo con no dejar `TU_CLAVE` tal cual: a mí me pasó y luego la aplicación no podía entrar.
3. **Decirle a la aplicación la contraseña.** Haz una copia del archivo `laliga.properties.example`, llámala
   `laliga.properties` (en la misma carpeta) y cambia `CAMBIAR_POR_TU_CLAVE` por la contraseña del paso 2.
   Este archivo no se sube a GitHub para que no se vea la contraseña.
4. **Abrir el proyecto.** En el IDE abre la carpeta como proyecto Maven y espera a que descargue las librerías.
5. **Ejecutar la clase `Launcher`** (`src/main/java/es/fraydiegotadeo/laliga/Launcher.java`). En IntelliJ ya está
   preparada la configuración **LaLiga App**. Hay que ejecutar `Launcher` y no `App`, porque si no sale el error
   *"JavaFX runtime components are missing"*.
6. **Esperar unos segundos.** La primera vez la aplicación se descarga sola todas las temporadas de football-data.co.uk
   y las guarda en MySQL. Después ya se abre en la pantalla de Próxima jornada.

A partir de ahí solo hay que hacer el paso 5. Cada vez que se abre, la aplicación busca los partidos nuevos y los
añade sin repetir los que ya tenía. Si no hay internet, funciona con lo que ya tiene guardado.

En vez del archivo `laliga.properties` también se pueden usar las variables de entorno `LALIGA_DB_URL`,
`LALIGA_DB_USER` y `LALIGA_DB_PASSWORD` (en `.env.example` hay un ejemplo).

**Opcional: calendario de football-data.org.** El calendario de football-data.co.uk tarda unos días en publicar la
jornada siguiente. Con una clave gratuita de [football-data.org](https://www.football-data.org/client/register) la
aplicación pide la próxima jornada a su API REST en cuanto la anterior se ha jugado (aunque queden partidos sueltos adelantados o aplazados). La clave se guarda en la
variable de entorno `LALIGA_API_KEY` o en `laliga.properties` (`api.clave=`); nunca se escribe en el código.

## Ejecutable para Windows

Para usar la aplicación sin IntelliJ ni Maven hay un ejecutable que lleva Java dentro (no hace falta instalarlo).

**Crearlo** (desde la carpeta del proyecto, con el JDK 21 instalado):

```
powershell -ExecutionPolicy Bypass -File empaquetar.ps1
```

El script compila, pasa las pruebas, reúne las librerías y llama a `jpackage` (viene con el JDK). Deja la carpeta
`target\dist\LaLigaStats` y el archivo `target\dist\LaLigaStats.zip` (unos 65 MB) para entregar. Es una carpeta y
no un instalador porque el instalador `.exe` de `jpackage` necesita además el programa WiX Toolset.

**Usarlo en otro ordenador:**

1. Descomprimir `LaLigaStats.zip` en una carpeta del usuario (por ejemplo el Escritorio), no en `Archivos de programa`,
   porque la aplicación guarda sus descargas en una carpeta `data` a su lado.
2. Hacer los pasos 1 y 2 de arriba en MySQL. `schema.sql` y `crear_usuario.sql` vienen dentro de la carpeta.
3. Copiar `laliga.properties.example` como `laliga.properties` en la misma carpeta que `LaLigaStats.exe` y poner la
   contraseña (y, si se quiere, la clave de football-data.org en `api.clave=`).
4. Abrir `LaLigaStats.exe` con doble clic.

La base de datos no la crea la aplicación sola a propósito: el usuario `laliga_app` solo tiene permisos para leer y
escribir datos (`SELECT, INSERT, UPDATE, DELETE`), no para crear tablas. Así, si alguien consiguiera su contraseña, no
podría borrar ni cambiar la estructura de la base de datos (principio de mínimo privilegio).

## Cómo funcionan las predicciones

Para cada partido calculo los goles que se espera que marque cada equipo, según lo que marca y lo que encaja en casa
y fuera comparado con la media de la liga. Con esos goles uso la **distribución de Poisson**, que da la probabilidad
de marcar 0, 1, 2... goles, y de ahí saco la probabilidad de 1, X y 2. Los córners, tarjetas, remates y faltas se
calculan con la misma idea. Cada partido se predice solo con los partidos jugados antes de su fecha.

Para comprobarlo he predicho todos los partidos de varias temporadas pasadas: acierta algo más de la mitad, y en
todas las temporadas mejora a decir siempre que gana el local.

La simulación usa el **método de Monte Carlo**: juega al azar los partidos que faltan con esas probabilidades, mira
cómo queda la clasificación y lo repite 10.000 veces.

Son estimaciones, no resultados seguros. El modelo no sabe nada de lesiones, fichajes ni cambios de entrenador.

## Cómo está organizado el código

El código está en `src/main/java/es/fraydiegotadeo/laliga` y lo he separado en paquetes:

| Paquete | Qué hay dentro |
|---|---|
| `model` | Las clases con los datos: partidos jugados y pendientes, la fila de un partido para la tabla, la ficha de un club y los nombres completos de los equipos |
| `importer` | Lo que descarga y lee los CSV de Football-Data y lo que pide el calendario a la API de football-data.org |
| `repository` | La conexión con MySQL y las consultas (JDBC con `PreparedStatement`) |
| `service` | Los cálculos: clasificación, jornadas, modelo de Poisson, comprobación del modelo, simulación y actualización de datos |
| `ui` | Las pantallas de JavaFX. Los colores y el diseño están en `src/main/resources/.../estilos.css` |

`App.java` es la ventana principal y `Launcher.java` solo sirve para arrancarla.

## Pruebas

Hay 73 pruebas con JUnit en 18 clases dentro de `src/test/java`: lectores de CSV y de la API, modelo de Poisson,
simulación, clasificación, jornadas, filtros, etc. No necesitan base de datos ni internet, y GitHub Actions las pasa
cada vez que se sube un cambio. Se pasan con botón derecho sobre `src/test/java` → Run tests, o desde la terminal con:

```
.\mvnw.cmd clean test
```

## Cosas que hay que saber

- Football-Data publica los resultados con unos días de retraso, así que la aplicación siempre va un poco por detrás.
- Los CSV no traen el número de jornada. Con la clave de football-data.org, desde la 2023/24 se usa la jornada
  oficial (los partidos adelantados o aplazados salen en su jornada). Sin clave, y en las temporadas anteriores a la
  2023/24, se calcula contando los partidos de cada equipo, y un aplazado sale en la jornada en la que se jugó.
- Próxima jornada enseña la jornada que toca (de viernes a lunes) y los partidos de otras jornadas que se juegan esa
  semana, cada uno con su número de jornada y si va adelantado o aplazado.
- En la clasificación, cuando dos equipos empatan a puntos se mira primero el enfrentamiento directo y después la
  diferencia de goles, como en LaLiga. No se aplica el juego limpio (fair play).
- Sin clave de football-data.org, cuando se termina una jornada la pantalla Próxima jornada enseña sus resultados
  hasta que football-data.co.uk publica la siguiente.
- Las estadísticas que no existen en una temporada (por ejemplo, los córners de los años 90) salen como "N/D".

## Más información

- [Manual de instalación](docs/manuales/MANUAL_INSTALACION.md), paso a paso desde el ZIP.
- [Manual de usuario](docs/manuales/MANUAL_USUARIO.md), con capturas de cada pantalla.
- [Diagramas](docs/DIAGRAMAS.md): casos de uso, entidad-relación y arquitectura.
- [Incidencias](docs/INCIDENCIAS.md): los fallos encontrados, cómo se reprodujeron y cómo se arreglaron.
- [Estado y planificación](docs/ESTADO_Y_PLAN.md) y [cumplimiento de la rúbrica](docs/MATRIZ_RUBRICA.md).

El repositorio con todo el historial de cambios y la documentación está en
https://github.com/yeraymoraan/estadisticas-laliga-dam

Para hacer el proyecto me he apoyado en un asistente de inteligencia artificial. He revisado y probado cada parte,
y el código está comentado para poder explicarlo.
