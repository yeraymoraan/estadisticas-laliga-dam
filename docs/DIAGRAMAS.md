# Diagramas del proyecto

Los diagramas se escriben en texto con [Mermaid](https://mermaid.js.org/) (archivos `.mmd` de `docs/diagramas/`)
y se exportan a PNG para la memoria con `docs/diagramas/exportar.ps1`. Así se pueden revisar y versionar en Git
como el código. Todos se han hecho a partir del código y de la base de datos reales (2/12/2026).

## 1. Casos de uso

![Diagrama de casos de uso](diagramas/casos_de_uso.png)

*Figura 1. Diagrama de casos de uso de LaLiga Stats.*

Mermaid no tiene un tipo de diagrama de casos de uso, así que se usa un diagrama de flujo: los óvalos son los
casos de uso, los rectángulos son los actores y el recuadro es el límite del sistema.

| Caso | Actor principal | Descripción | Servicios externos |
|---|---|---|---|
| CU-01 Actualizar los datos | Usuario (botón «Actualizar datos»); también se ejecuta solo al abrir la aplicación | Descarga los CSV de las temporadas que faltan y de la temporada en curso y los guarda en MySQL sin duplicar partidos. Con clave de la API guarda la jornada oficial de cada partido y descarga escudos y datos de los clubes | Football-Data.co.uk, football-data.org, TheSportsDB |
| CU-02 Consultar la predicción de la próxima jornada | Usuario | Muestra la probabilidad de victoria local, empate y victoria visitante de cada partido de la próxima jornada (modelo de Poisson), el marcador más probable y las estadísticas esperadas; si el partido ya se jugó, el resultado real y si se acertó | Football-Data.co.uk (calendario), football-data.org (próxima jornada) |
| CU-03 Simular el final de la temporada | Usuario | Juega 10.000 veces los partidos que faltan (Monte Carlo) y muestra, por equipo, la posición media, los puntos finales esperados y la probabilidad de ser campeón, entrar en Champions o descender | — (usa los datos de MySQL) |
| CU-04 Consultar la clasificación | Usuario | Calcula la clasificación con los criterios de desempate del reglamento | — |
| CU-05 Consultar y filtrar partidos | Usuario | Lista los partidos por jornada y los filtra por equipo, casa/fuera y fechas | — |
| CU-06 Consultar la ficha de un equipo | Usuario | Muestra escudo, datos del club, balance, racha, medias en casa y fuera y el gráfico de puntos | — |
| CU-07 Elegir temporada | Usuario | Cambia la temporada de las pantallas Clasificación, Partidos y Equipos. Es una extensión («extend») de CU-04, CU-05 y CU-06 | — |
| CU-08 Volver a la pantalla anterior | Usuario | Vuelve a la pantalla y la temporada que se estaban viendo antes | — |

## 2. Entidad-relación

![Diagrama entidad-relación](diagramas/entidad_relacion.png)

*Figura 2. Diagrama entidad-relación de la base de datos `laliga_dam` (`sql/schema.sql`).*

Se usa la notación «pata de gallo»: `||` es «uno y solo uno» y `o{` es «cero o muchos».

- **TEMPORADAS – PARTIDOS (1:N):** cada partido pertenece a una temporada y una temporada tiene muchos partidos.
- **EQUIPOS – PARTIDOS (dos relaciones 1:N):** cada partido tiene un equipo local y un equipo visitante, que son
  dos claves foráneas distintas a la misma tabla.
- **TEMPORADAS – EQUIPOS (N:M) mediante PARTICIPANTES:** un equipo juega muchas temporadas y una temporada tiene
  muchos equipos. La relación N:M se resuelve con una tabla intermedia cuya clave primaria es la pareja
  (`temporada_id`, `equipo_id`).

Restricciones que protegen los datos (comprobadas en MySQL 26.10):

- `UNIQUE (temporada_id, equipo_local_id, equipo_visitante_id)`: en una liga cada equipo recibe a otro una sola vez
  por temporada. Por eso se puede volver a importar un CSV sin duplicar partidos.
- `CHECK (equipo_local_id <> equipo_visitante_id)`: un equipo no puede jugar contra sí mismo.
- `CHECK` de los goles: o están los dos (partido jugado) o ninguno (partido sin resultado).
- Las estadísticas (remates, córneres, tarjetas, faltas) admiten `NULL`: si la fuente no trae el dato se guarda
  `NULL` y la aplicación muestra «N/D», nunca un 0 inventado.
- `jornada` admite `NULL`: solo se guarda la jornada oficial cuando la da football-data.org (desde la 2023/24).

El esquema está en tercera forma normal: cada dato se guarda una sola vez (el nombre del equipo solo está en
`equipos` y los partidos lo referencian por su `id`).

**Limitación conocida:** la tabla `participantes` se rellena al importar (684 filas), pero la aplicación actual no
la consulta: los equipos de cada temporada se obtienen de sus partidos. Se mantiene porque representa la relación
N:M del modelo y no afecta al funcionamiento.

Datos guardados el 2/12/2026: 34 temporadas, 48 equipos, 684 participaciones y 12 843 partidos.

## 3. Arquitectura por capas

![Diagrama de arquitectura](diagramas/arquitectura.png)

*Figura 3. Paquetes de `es.fraydiegotadeo.laliga` y sus dependencias.*

Las flechas significan «usa a». Cada capa solo conoce a la de debajo:

- **ui (JavaFX):** `App` crea la ventana, el menú y el historial del botón Volver; cada `Vista...` dibuja una pantalla.
  Las vistas solo llaman a la capa *service*.
- **service:** la lógica. Calcula clasificaciones, jornadas, estadísticas, predicciones y simulaciones, y decide qué
  hay que descargar. No sabe nada de JavaFX, por eso se puede probar con JUnit sin abrir la ventana.
- **repository (JDBC):** el único sitio con SQL. Usa `PreparedStatement` y lee la conexión de variables de entorno.
- **importer:** descarga los CSV y llama a la API REST; convierte lo descargado en objetos del paquete *model*.
- **model:** *records* inmutables que pasan de una capa a otra.

Las dos flechas punteadas son las excepciones a esa regla. `App` lee directamente del repositorio los partidos de
la temporada para pasárselos a las vistas y a `SimulacionService`, sin un servicio intermedio. `ClubesService` lee
`data/clubes.json` del disco sin pasar por *importer*.
