# Manual de usuario · LaLiga Stats

LaLiga Stats muestra estadísticas de la Primera División española desde la temporada 1993/94, predice los partidos
de la próxima jornada y simula cómo puede terminar la liga. Para instalarla, ver el
[manual de instalación](MANUAL_INSTALACION.md).

Todas las capturas son de la aplicación real (`LaLigaStats.exe`) con los datos del 2 de diciembre de 2026.

## 1. La ventana

![Pantalla Próxima jornada](img/01_proxima_jornada.png)

*Figura 1. Ventana principal, en la pantalla Próxima jornada.*

| Zona | Qué hace |
|---|---|
| **Menú de la izquierda** | Cambia entre las cinco pantallas: Próxima jornada, Simulación, Clasificación, Partidos y Equipos. La pantalla activa sale en morado |
| **Volver** | Vuelve a la pantalla y la temporada que se estaban viendo antes, como el botón «atrás» del navegador. Está gris cuando no hay nada a lo que volver |
| **Selector de temporada** (arriba a la derecha) | Elige la temporada en Clasificación, Partidos y Equipos. No aparece en Próxima jornada ni en Simulación porque esas dos pantallas siempre usan la temporada en curso |
| **Actualizar datos** (abajo a la izquierda) | Busca partidos nuevos en internet y los guarda. La aplicación ya lo hace sola cada vez que se abre |
| **Estado** (debajo del botón) | Fecha del último partido guardado y avisos, por ejemplo si no hay conexión |

Tabla: Partes de la ventana

## 2. Próxima jornada

Es la pantalla que sale al abrir la aplicación (figura 1). Arriba indica el número de la jornada, cuántos partidos
hay y entre qué fechas. Si se juegan antes partidos de otras jornadas (adelantados o aplazados), se incluyen y su
tarjeta lo indica, por ejemplo «Jornada 23 · Miércoles 02/12 · adelantado». Debajo hay una tarjeta por partido con:

- La **barra 1 X 2**: el trozo de cada color es proporcional a la probabilidad de victoria local (1), empate (X) y
  victoria visitante (2). El resultado más probable se resalta.
- El **marcador más probable**, los **goles esperados** de cada equipo y la probabilidad de que haya **más de 2,5 goles**.
- Los **córners, amarillas, remates y faltas** que se esperan para cada equipo (son medias, por eso llevan decimales).
- Si el partido ya se ha jugado, el resultado real con la etiqueta **Acertado** (verde) o **Fallado** (roja).

Las probabilidades salen del modelo de Poisson y solo usan partidos anteriores a la fecha de cada encuentro. Son
estimaciones, no resultados seguros.

## 3. Simulación

![Pantalla Simulación](img/02_simulacion.png)

*Figura 2. Simulación del final de la temporada 2026/27.*

La aplicación juega 10 000 veces los partidos que quedan de la temporada en curso y resume los resultados. La tarjeta
de arriba indica cuántos partidos se han jugado y cuántos se simulan en cada temporada.

| Columna | Significado |
|---|---|
| POS. MEDIA | Puesto medio del equipo en las 10 000 simulaciones. La tabla está ordenada por esta columna |
| PTS HOY | Puntos que lleva ahora |
| PTS FINAL | Puntos con los que terminaría, de media |
| GOLES y DG | Goles a favor y diferencia de goles al final, de media |
| CAMPEÓN, CHAMPIONS, DESCENSO | Probabilidad de quedar primero, entre los cuatro primeros o entre los tres últimos. «–» significa que no ha pasado en ninguna simulación |

Tabla: Columnas de la pantalla Simulación

El color del número de la izquierda indica la zona: azul Champions League, naranja Europa League, verde Conference
League y rojo descenso. El modelo no conoce fichajes, lesiones ni cambios de entrenador.

## 4. Clasificación

![Clasificación de la temporada en curso](img/03_clasificacion.png)

*Figura 3. Clasificación de la temporada 2026/27.*

Muestra la tabla de la temporada elegida, calculada con los resultados guardados: partidos jugados (PJ), victorias (V),
empates (E), derrotas (D), goles a favor (GF) y en contra (GC), diferencia de goles (DG) y puntos (PTS).

- Si dos o más equipos empatan a puntos, se ordenan como en el reglamento: primero los enfrentamientos directos y
  después la diferencia de goles.
- Hasta la 1994/95 la victoria valía 2 puntos; desde la 1995/96 vale 3, y la aplicación lo tiene en cuenta.
- Los colores de las zonas solo salen en la temporada en curso. En las pasadas no, porque el reparto de plazas era
  otro (figura 4).

![Clasificación de una temporada pasada](img/04_clasificacion_pasada.png)

*Figura 4. Clasificación de la temporada 1995/96, con 22 equipos y sin colores de zona.*

**Cambiar de temporada:** pulsar el selector de arriba a la derecha y elegir la temporada en la lista. Con el
selector abierto también se puede usar el teclado: flechas, Inicio, Fin e Intro.

## 5. Partidos

![Pantalla Partidos por jornada](img/05_partidos.png)

*Figura 5. Partidos de la jornada 14 de la temporada 2026/27.*

Lista los partidos de la temporada elegida, jornada a jornada, con su resultado y sus estadísticas (remates, remates a
puerta, córners, tarjetas y faltas). Las cifras van siempre en orden local - visitante. Si la fuente no tiene un dato,
sale **N/D** (no disponible), nunca un 0 inventado.

- **‹ y ›** pasan a la jornada anterior o a la siguiente. El desplegable del centro va directamente a una jornada.
- La columna **J** (jornada) solo sale al filtrar, porque entonces la tabla mezcla partidos de varias jornadas.
- Desde la 2023/24 la jornada es la oficial. En las temporadas anteriores se calcula con los partidos que lleva cada
  equipo, así que un partido aplazado sale en la jornada en la que se jugó.

### Filtrar partidos

![Partidos filtrados por equipo](img/06_partidos_filtro.png)

*Figura 6. Partidos del Real Betis en la temporada 2026/27.*

1. Escribir el nombre de un equipo en **Buscar equipo…** Se ven todos sus partidos de la temporada y se desactiva la
   navegación por jornadas.
2. En el desplegable de campo elegir **Casa y fuera**, **Solo en casa** o **Solo fuera**. Solo se activa cuando hay un
   equipo escrito.
3. **Desde** y **Hasta** limitan los partidos a un rango de fechas. Se pueden usar con o sin equipo.
4. **Quitar filtros** borra todos los filtros y vuelve a la vista por jornadas.

Encima de la tabla se indica cuántos partidos cumplen los filtros.

## 6. Equipos

![Ficha de un equipo](img/07_equipos.png)

*Figura 7. Ficha del Alavés en la temporada 2026/27.*

1. Elegir el equipo en el desplegable de arriba. La lista tiene los equipos de la temporada elegida (y el que ya
   estaba elegido, aunque esa temporada no jugara en Primera).
2. La ficha muestra:
   - **Datos del club:** escudo, año de fundación, estadio actual y colores. Solo están los de los equipos que han
     jugado en Primera desde la 2023/24 (es lo que da football-data.org).
   - **Balance de la temporada:** puntos, partidos jugados en casa y fuera, victorias, empates y derrotas, y los
     resultados de los **últimos partidos** (V victoria, E empate, D derrota).
   - **Puntos partido a partido:** gráfico con los puntos acumulados después de cada partido jugado.
   - **Medias por partido:** goles, remates, córners, tarjetas y faltas en casa, fuera y en total. En cada una,
     **FAVOR** es lo que hace el equipo (por ejemplo, goles marcados) y **CONTRA** lo que le hacen sus rivales
     (goles recibidos). La columna **N.º** dice con cuántos partidos se ha calculado cada media.
   - **Partidos de la temporada:** la lista de sus partidos, más abajo (hay que bajar con la rueda del ratón). Salen
     los dos equipos y las cifras en orden local - visitante; el cuadradito **V / E / D** es el resultado del equipo
     elegido. La tabla tiene su propia barra de desplazamiento.

Si se cambia a una temporada en la que el equipo no estaba en Primera, la ficha lo indica en vez de cambiar de equipo
(figura 8). En los clubes que ya desaparecieron, el escudo es el del club que se fundó después y la ficha lo avisa.

![Equipo que no jugó en Primera esa temporada](img/08_equipos_sin_partidos.png)

*Figura 8. El Alavés en la temporada 1995/96, cuando jugaba en una división inferior.*

## 7. Uso con el teclado

- **Tab** pasa de un control al siguiente y **Mayús + Tab** vuelve al anterior. El control que tiene el foco se ve
  con un borde (blanco en el menú, morado en el resto).
- En el menú, las **flechas ↑ y ↓** cambian de pantalla.
- **Espacio** pulsa el botón que tiene el foco (por ejemplo «Actualizar datos» o «Volver»).

La ventana se puede hacer más pequeña hasta 1000 × 650 píxeles. A ese tamaño algunas columnas de Partidos y
Simulación se abrevian con «…»; al hacer la ventana más ancha se ven enteras.

## 8. Preguntas frecuentes

**¿De dónde salen los datos?** Los resultados y las estadísticas, de los CSV de Football-Data.co.uk. La jornada oficial,
la próxima jornada, los escudos y los datos de los clubes, de la API de football-data.org. Los escudos de los equipos
que bajaron antes de 2023, de TheSportsDB.

**¿Funciona sin internet?** Sí, con los datos que ya tiene guardados. El estado de abajo a la izquierda avisa de que
no hay conexión. Próxima jornada usa el último calendario descargado, así que la primera vez hace falta internet.

**¿Por qué un equipo sale con un círculo con letras?** Porque no hay escudo descargado para él (por ejemplo, si no se
ha configurado la clave de football-data.org). El círculo lleva sus iniciales.

**¿Las predicciones son seguras?** No. Son probabilidades calculadas con un modelo estadístico a partir de los
partidos anteriores.
