**Quién lo hace.** LaLiga Stats es el proyecto individual de Yeray Morán Martín para el módulo de Proyecto del ciclo de Desarrollo de Aplicaciones Multiplataforma (IES Fray Diego Tadeo González, curso 2026-2027).

**La idea.** Una aplicación de escritorio que reúne todos los partidos de la Primera División española desde la temporada 1993/94, calcula sus estadísticas, predice los partidos de la próxima jornada y simula cómo puede terminar la liga.

**Qué problema resuelve.** Los datos de fútbol están repartidos en muchas webs y las herramientas profesionales, como la plataforma de análisis de LaLiga, solo las pueden usar los clubes. Un aficionado que quiere comparar temporadas, ver las medias de un equipo o saber qué probabilidad tiene de ganar un partido tiene que buscar en varios sitios y no puede trabajar sin conexión.

**Para quién es.**

- Aficionados y jugadores de ligas *fantasy* que quieren estadísticas y predicciones.
- Medios pequeños o blogs que necesitan datos de otras temporadas sin pagar a un proveedor.
- Profesores y alumnos, como ejemplo de estadística aplicada a datos reales.

**La solución.** LaLiga Stats está hecha en Java 21 con JavaFX y guarda los datos en MySQL:

- Descarga sola los resultados y las estadísticas desde Football-Data.co.uk y la jornada oficial, los escudos y el calendario desde la API REST de football-data.org. Al abrirla, añade los partidos nuevos sin repetir los que ya tenía, y sin internet funciona con lo guardado.
- Tiene cinco pantallas: Próxima jornada, Simulación, Clasificación, Partidos y Equipos.
- Predice cada partido con un modelo de Poisson que solo usa partidos jugados antes de su fecha; en las pruebas con temporadas pasadas acierta entre el 51 % y el 53 % de los resultados, más que un modelo de referencia.
- Simula 10.000 veces los partidos que faltan (método de Monte Carlo) para dar la probabilidad de ser campeón, entrar en Champions o descender.
- Si un dato no existe, lo indica con «N/D», nunca con un 0 inventado.

Se entrega como un ejecutable para Windows que lleva Java dentro, con 72 pruebas automáticas, manuales de instalación y de usuario y el código en GitHub.
