# Necesidades del sector productivo y de la organización de la empresa

> **Borrador para la memoria (2/12/2026).** Preparado con ayuda de IA a partir de las fuentes citadas al final,
> consultadas el 2/12/2026. Antes de pasarlo a la plantilla, Yeray lo revisa y lo reescribe con sus palabras.
> Las cifras de las fuentes se copian tal cual; donde las fuentes no coinciden, se dice.

## 1. El sector: análisis de datos en el fútbol

LaLiga Stats pertenece al sector del **análisis de datos deportivos** (*sports analytics*): empresas que recogen
datos de los partidos, los procesan y los convierten en estadísticas, predicciones o herramientas para clubes,
medios y aficionados.

Es un sector en crecimiento, aunque las estimaciones de tamaño varían mucho según la consultora:

- MarketsandMarkets calcula un mercado mundial de 2.290 millones de dólares en 2025 y prevé 5.190 millones en 2031 [1].
- Technavio sitúa solo el segmento del fútbol en 1.470 millones de dólares en 2024 y lo señala como el deporte que más
  tira del mercado, por su alcance mundial y por el fichaje basado en datos [2].

Estas cifras no coinciden entre sí, por lo que solo sirven como indicación de la tendencia: el uso de datos en el
deporte crece.

El interés del público también es alto. Según un estudio de la propia LaLiga (enero de 2026), el 87 % de los
aficionados españoles ve partidos en casa al menos una vez al mes [3], y en la temporada 2025/26 Primera y Segunda
División sumaron 17.535.164 espectadores en los estadios [4].

## 2. Clasificación de las empresas relacionadas

| Tipo de empresa | Ejemplos | Servicios que ofrecen | Clientes |
|---|---|---|---|
| Liga y su división tecnológica | LaLiga Tech | Mediacoach (desde la temporada 2010/11; desde julio de 2025, Sportian Performance): vídeo y datos de cada partido para los cuerpos técnicos de Primera y Segunda [5][6]. Beyond Stats: portal gratuito de estadísticas avanzadas para aficionados y medios, hecho con Microsoft Azure, con más de 3,5 millones de datos por partido [7] | Clubes, medios, aficionados |
| Proveedores de datos | Opta; Football-Data.co.uk y football-data.org (usados en este proyecto) | Datos de eventos de partido (goles, remates, tarjetas…), calendarios y resultados, en archivos o mediante API. LaLiga Fantasy puntúa a los jugadores con datos de Opta [8] | Medios, juegos, desarrolladores |
| Consultoras y *startups* de *scouting* | Driblab (Madrid, fundada en 2017) | Plataforma de análisis de jugadores (driblabPRO, con más de 200.000 jugadores y 180 competiciones) y consultoría. Tiene un acuerdo con la RFEF para formación [9][10] | Clubes, federaciones |
| Clubes de fútbol | Departamentos de análisis (por ejemplo, UD Las Palmas o Deportivo Alavés) | Análisis de rivales y del propio equipo con los datos de la liga [7] | Uso interno |
| Medios y juegos *fantasy* | Biwenger (ligado a Diario AS), LaLiga Fantasy | Estadísticas para el aficionado y juegos de gestión de equipos basados en datos reales [8] | Aficionados |

### Organización habitual

En una empresa pequeña de software de datos deportivos suelen existir estas áreas (estructura típica, no la de una
empresa concreta):

- **Dirección y producto:** decide qué se construye y para qué cliente.
- **Ingeniería de datos:** obtiene los datos de los proveedores, los limpia y los guarda en una base de datos.
- **Análisis y modelos:** crea las métricas y los modelos de predicción.
- **Desarrollo de aplicaciones:** hace las aplicaciones de escritorio, web o móvil que usa el cliente. Es el puesto
  que corresponde al perfil de Desarrollo de Aplicaciones Multiplataforma.
- **Comercial y atención al cliente.**

### Necesidades más demandadas

- Juntar datos de **varias fuentes** (resultados, calendario, escudos) y mantenerlos **actualizados**.
- Mostrar los datos de forma **clara**, con tablas y gráficos que entienda alguien que no es experto.
- **Predicciones explicables**: que el usuario sepa de dónde sale cada probabilidad.
- **Fiabilidad de los datos**: distinguir un dato que falta de un cero.

## 3. Oportunidades de negocio y características del proyecto

Las herramientas profesionales, como Mediacoach, están reservadas a los clubes [5]. Los portales gratuitos, como
Beyond Stats, son páginas web con el análisis de cada jornada [7]. Queda un hueco para una herramienta de escritorio
**sencilla, gratuita y basada en datos abiertos**, que reúna todo el histórico desde la 1993/94, funcione sin conexión
y además prediga y simule. Estaría dirigida a:

- aficionados y jugadores de ligas *fantasy* que quieren estadísticas y predicciones;
- medios pequeños o blogs que necesitan datos históricos sin pagar a un proveedor;
- docencia: ejemplo de cómo aplicar estadística (Poisson, Monte Carlo) a datos reales.

De esas necesidades salen las características de LaLiga Stats:

| Necesidad | Cómo la cubre LaLiga Stats |
|---|---|
| Datos de varias fuentes y actualizados | Descarga automática de los CSV de Football-Data.co.uk desde la 1993/94 y de la API REST de football-data.org |
| Uso sin conexión | Los datos se guardan en MySQL; sin internet funciona con lo guardado |
| Visualización clara | Interfaz JavaFX con tablas, escudos, gráfico de puntos y colores por zona |
| Predicciones explicables | Modelo de Poisson y simulación de Monte Carlo documentados, que solo usan partidos anteriores a cada fecha |
| Fiabilidad de los datos | Un dato que no existe se guarda como `NULL` y se muestra «N/D», nunca 0 |

**Limitaciones para un uso comercial:**

- **Condiciones de los proveedores.** Antes de vender la aplicación habría que revisar las condiciones de uso de los
  proveedores de datos. Las de football-data.org remiten a su página de precios para los límites de cada plan [11].
- **Escudos.** Son marcas de los clubes; por eso no se suben al repositorio.
- **Apuestas.** El proyecto no está pensado para ellas: las predicciones son estimaciones estadísticas.

## 4. Obligaciones fiscales, laborales y de prevención, y ayudas

Si el proyecto se convirtiera en una actividad económica en España, habría que tener en cuenta lo siguiente.

### Forma jurídica

- **Trabajador autónomo:** alta en Hacienda y en el Régimen Especial de Trabajadores Autónomos. Desde 2023 la cuota
  depende de los rendimientos netos (15 tramos); en 2026 sigue la **tarifa plana de 80 € al mes** durante los primeros
  12 meses [12].
- **Sociedad limitada:** desde la Ley 18/2022, de creación y crecimiento de empresas, se puede constituir con un
  capital mínimo de 1 € [13].

### Obligaciones fiscales

- **IVA** en las ventas de licencias o servicios (tipo general del 21 %).
- **IRPF** si se trabaja como autónomo, o **Impuesto sobre Sociedades** si se crea una sociedad.

### Obligaciones laborales

- Si se contrata a personal, el convenio de referencia es el **XIX Convenio colectivo estatal de empresas de
  consultoría, tecnologías de la información y estudios de mercado y de la opinión pública** (BOE de 16 de abril de
  2025), vigente de 2025 a 2027 [14].
- El teletrabajo, muy habitual en el desarrollo de software, se regula en la Ley 10/2021, de trabajo a distancia.

### Prevención de riesgos laborales

- Se aplica la **Ley 31/1995, de Prevención de Riesgos Laborales**.
- Para el trabajo con ordenadores, el **Real Decreto 488/1997** sobre pantallas de visualización obliga a la empresa a
  formar e informar a los trabajadores y a vigilar su salud [15]. El INSST ofrece una guía técnica y un test para
  evaluar el puesto [16].
- Los riesgos principales del puesto son la fatiga visual, las posturas forzadas y el estrés.

### Protección de datos

LaLiga Stats no guarda datos personales de sus usuarios: solo resultados y estadísticas públicas de partidos. Si en
el futuro hubiera cuentas de usuario, se aplicaría el Reglamento General de Protección de Datos.

### Ayudas y subvenciones

- **Tarifa plana de autónomos** (ver arriba).
- **Kit Digital:** programa público de ayudas para digitalizar pymes y autónomos. A fecha de consulta no consta una
  convocatoria abierta en 2026: la Orden TDF/39/2026 permite convocar nuevas ayudas, pero a finales de agosto de 2026
  todavía faltaba la resolución que las abriera [17].
- Otras líneas para emprendedores, como los préstamos de ENISA. Hay que comprobar sus convocatorias en el momento de
  solicitarlas.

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
