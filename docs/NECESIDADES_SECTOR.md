# Necesidades del sector productivo y de la organización de la empresa

## 1. El sector: los datos en el fútbol

LaLiga Stats entra dentro del **análisis de datos deportivos** (en inglés, *sports analytics*). Son empresas que
recogen los datos de los partidos, los ordenan y los convierten en estadísticas, predicciones o programas para clubes,
medios de comunicación y aficionados.

Es un sector que está creciendo. Dos consultoras dan estas cifras:

- MarketsandMarkets dice que el mercado mundial de todos los deportes movió 2.290 millones de dólares en 2025 y que
  llegará a 5.190 millones en 2031 [1].
- Technavio dice que solo el fútbol movió 1.470 millones de dólares en 2024 y que es el deporte que más empuja el
  mercado, porque se sigue en todo el mundo y porque los clubes cada vez fichan más mirando datos [2].

Las dos cifras no se pueden comparar: son de años distintos, una es de todos los deportes y la otra solo del fútbol, y
cada consultora calcula el mercado a su manera. No sirven para saber el tamaño exacto, pero las dos dicen lo mismo: cada
vez se usan más datos en el deporte y el fútbol es una parte importante.

Además, el fútbol tiene mucho público en España. Según un estudio de LaLiga de enero de 2026, el 87 % de los
aficionados ve partidos en casa por lo menos una vez al mes [3]. En la temporada 2025/26, entre Primera y Segunda
División fueron 17.535.164 espectadores a los estadios [4].

## 2. Tipos de empresas relacionadas con el proyecto

| Tipo de empresa | Ejemplos | Qué hacen | Para quién |
|---|---|---|---|
| La liga y su parte tecnológica | LaLiga Tech | Mediacoach, que existe desde la temporada 2010/11 y desde julio de 2025 se llama Sportian Performance: vídeo y datos de cada partido para los entrenadores y analistas de los equipos de Primera y Segunda [5][6]. Beyond Stats: una web gratis con estadísticas avanzadas, hecha con Microsoft Azure, que saca más de 3,5 millones de datos de cada partido [7] | Clubes, medios y aficionados |
| Proveedores de datos | Opta; Football-Data.co.uk y football-data.org (los que usa este proyecto) | Venden o dan los datos de los partidos (goles, remates, tarjetas…), los calendarios y los resultados, en archivos o con una API. Por ejemplo, LaLiga Fantasy puntúa a los jugadores con los datos de Opta [8] | Medios, juegos y programadores |
| Empresas de búsqueda de jugadores (*scouting*) | Driblab, de Madrid, creada en 2017 | Una plataforma para analizar jugadores (driblabPRO, con más de 200.000 jugadores y 180 competiciones) y asesoramiento a clubes. Tiene un acuerdo con la Federación Española de Fútbol para cursos de formación [9][10] | Clubes y federaciones |
| Clubes de fútbol | Departamentos de análisis, como los de la UD Las Palmas o el Deportivo Alavés | Estudian al rival y a su propio equipo con los datos que les da la liga [7] | El propio club |
| Medios y juegos *fantasy* | Biwenger (del Diario AS) y LaLiga Fantasy | Estadísticas para el aficionado y juegos en los que cada uno hace su equipo con jugadores reales [8] | Aficionados |

### Cómo se organiza una empresa así

Una empresa pequeña que hace programas de datos deportivos suele tener estas partes. Es la organización típica, no la
de una empresa en concreto:

- **Dirección y producto:** decide qué programa se hace y para qué cliente.
- **Datos:** consigue los datos de los proveedores, los limpia y los guarda en una base de datos.
- **Análisis:** crea las estadísticas y los modelos que predicen resultados.
- **Desarrollo:** programa las aplicaciones de escritorio, web o móvil que usa el cliente. Es el trabajo que
  corresponde a un técnico de Desarrollo de Aplicaciones Multiplataforma.
- **Ventas y atención al cliente.**

### Qué necesitan estas empresas

- Juntar datos que vienen de **sitios distintos** (resultados, calendario, escudos) y tenerlos **al día**.
- Enseñar los datos de forma **clara**, con tablas y gráficos que entienda cualquiera, no solo un experto.
- **Predicciones que se puedan explicar**: que el usuario sepa de dónde sale cada porcentaje.
- **Datos fiables**: no confundir un dato que no existe con un cero.

## 3. Oportunidades de negocio y qué tiene que tener el proyecto

Las herramientas profesionales, como Mediacoach, solo las pueden usar los clubes [5]. Las gratuitas, como Beyond
Stats, son páginas web con el análisis de cada jornada [7]. Falta un programa de escritorio **sencillo, gratis y con
datos abiertos**, que tenga todas las temporadas desde la 1993/94, funcione sin internet y además prediga partidos y
simule cómo acaba la liga. Lo podrían usar:

- aficionados y gente que juega a ligas *fantasy* y quiere estadísticas y predicciones;
- medios pequeños o blogs que necesitan datos de otras temporadas sin pagar a un proveedor;
- profesores y alumnos, como ejemplo de cómo se aplica la estadística (Poisson y Monte Carlo) a datos reales.

De estas necesidades salen las características de LaLiga Stats:

| Necesidad | Cómo la resuelve LaLiga Stats |
|---|---|
| Datos de varios sitios y al día | Descarga sola los CSV de Football-Data.co.uk desde la 1993/94 y consulta la API REST de football-data.org |
| Funcionar sin internet | Guarda los datos en MySQL; sin conexión sigue funcionando con lo guardado |
| Datos claros | Interfaz en JavaFX con tablas, escudos, un gráfico de puntos y colores para cada zona de la clasificación |
| Predicciones que se puedan explicar | Modelo de Poisson y simulación de Monte Carlo explicados en la documentación; solo usan partidos jugados antes de cada fecha |
| Datos fiables | Si un dato no existe se guarda como `NULL` y sale «N/D», nunca un 0 |

**Lo que habría que resolver para venderlo:**

- **Condiciones de los proveedores.** Habría que revisar qué permiten los proveedores de datos. Las condiciones de
  football-data.org mandan a su página de precios para ver los límites de cada plan [11].
- **Escudos.** Son marcas de los clubes; por eso no se suben al repositorio.
- **Apuestas.** El programa no está pensado para apostar: las predicciones son solo estimaciones.

## 4. Obligaciones fiscales, laborales y de prevención, y ayudas

Si LaLiga Stats se convirtiera en un negocio en España, habría que cumplir con lo siguiente.

### Cómo darse de alta

- **Como autónomo:** alta en Hacienda y en la Seguridad Social (Régimen Especial de Trabajadores Autónomos). Desde
  2023 se paga según lo que se gana (hay 15 tramos), y en 2026 sigue la **tarifa plana de 80 € al mes** durante los
  primeros 12 meses [12].
- **Como sociedad limitada:** desde la Ley 18/2022, de creación y crecimiento de empresas, se puede crear con solo
  1 € de capital [13].

### Impuestos

- **IVA** al vender licencias o servicios (el tipo general es el 21 %).
- **IRPF** si se trabaja como autónomo, o **Impuesto sobre Sociedades** si se crea una sociedad.

### Si se contrata a alguien

- El convenio que se aplica es el **XIX Convenio colectivo estatal de empresas de consultoría, tecnologías de la
  información y estudios de mercado y de la opinión pública**, publicado en el BOE el 16 de abril de 2025 y vigente de
  2025 a 2027 [14]. Fija, entre otras cosas, los sueldos mínimos.
- El teletrabajo, que es muy normal entre programadores, está regulado por la Ley 10/2021, de trabajo a distancia.

### Prevención de riesgos laborales

- Se aplica la **Ley 31/1995, de Prevención de Riesgos Laborales**.
- Para trabajar con ordenador está el **Real Decreto 488/1997**, sobre pantallas de visualización. Obliga a la empresa
  a formar e informar a los trabajadores y a vigilar su salud [15]. El INSST tiene una guía y un test para comprobar si
  el puesto de trabajo está bien [16].
- Los riesgos principales de este trabajo son el cansancio de la vista, las malas posturas y el estrés.

### Protección de datos

LaLiga Stats no guarda datos personales de nadie: solo resultados y estadísticas de partidos, que son públicos. Si más
adelante tuviera cuentas de usuario, habría que cumplir el Reglamento General de Protección de Datos.

### Ayudas

- La **tarifa plana de autónomos** (explicada arriba).
- El **Kit Digital**, ayudas del Gobierno para que pymes y autónomos se digitalicen. La última noticia encontrada, de
  agosto de 2026, decía que la Orden TDF/39/2026 permite sacar nuevas ayudas, pero que faltaba la resolución que las
  abriera [17]; habría que comprobar si ya hay convocatoria.
- Otras ayudas para emprendedores, como los préstamos de ENISA. Habría que mirar si están abiertas en el momento de
  pedirlas.

## Fuentes (consultadas el 2/12/2026)

1. MarketsandMarkets. *Sports Analytics Market*. <https://www.marketsandmarkets.com/Market-Reports/sports-analytics-market-35276513.html>
2. Technavio. *Sports Analytics Market Industry Analysis*. <https://technavio.com/report/sports-analytics-market-industry-analysis>
3. LaLiga. *La familia, origen de la afición al fútbol según el 52 % de los españoles*. <https://www.laliga.com/noticias/la-familia-origen-de-la-aficion-al-futbol-segun-el-52percent-de-los-espanoles>
4. LaLiga. *LaLiga supera los 17,5 millones de espectadores y alcanza un nuevo récord de asistencia*. <https://www.laliga.com/noticias/laliga-supera-los-175-millones-de-espectadores-y-alcanza-un-nuevo-record-de-asistencia>
5. LaLiga. *After more than a decade of innovation in Spanish football, Mediacoach is becoming Sportian Performance*. <https://www.laliga.com/en-CA/news/after-more-than-a-decade-of-innovation-in-spanish-football-mediacoach-is-becoming-sportian-performance>
6. El Independiente (16/07/2025). *Mediacoach, la plataforma de análisis técnico que utilizan todos los clubes de LaLiga, pasa a llamarse Sportian Performance*. <https://www.elindependiente.com/economia/2025/07/16/mediacoach-la-plataforma-de-analisis-tecnico-que-utilizan-todos-los-clubes-de-laliga-pasa-a-llamarse-sportian-performance/amp/>
7. LaLiga. *Beyond Stats*. <https://www.laliga.com/es-GB/beyondstats>
8. Jornada Perfecta. *LaLiga Fantasy* y *Biwenger*. <https://www.jornadaperfecta.com/laliga-fantasy/> y <https://jornadaperfecta.com/biwenger/>
9. Driblab. *Football Scouting*. <https://driblab.com/servicios-driblab/scouting>
10. RFEF. Acuerdo con Driblab. <https://rfef.es/es/node/81451>
11. football-data.org. *General Terms and Conditions*. <https://api.football-data.org/register>
12. Wolters Kluwer (22/05/2026). *Cuotas de autónomos 2026*. <https://www.wolterskluwer.com/es-es/expert-insights/cuotas-autonomos-2026>
13. Ley 18/2022, de 28 de septiembre, de creación y crecimiento de empresas. BOE.
14. XIX Convenio colectivo estatal de empresas de consultoría, tecnologías de la información y estudios de mercado y de la opinión pública. BOE-A-2025-7766. <https://www.boe.es/boe/dias/2025/04/16/pdfs/BOE-A-2025-7766.pdf>
15. Real Decreto 488/1997, de 14 de abril, sobre pantallas de visualización. <https://www.boe.es/eli/es/rd/1997/04/14/488/con>
16. INSST. *Trabajo con pantallas de visualización*. <https://www.insst.es/herramientas-de-prl-para-trabajo-con-ordenadores>
17. Law&Trends. *La Orden TDF/39/2026 abre la puerta a nuevas ayudas del Kit Digital*. <https://www.lawandtrends.com/noticias/derecho-de-las-tics/la-orden-tdf-39-2026-abre-la-puerta-a-nuevas-ayudas-del-kit-digital-1.html>
