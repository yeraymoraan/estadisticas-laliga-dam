# Instrucciones de colaboración — LaLiga Stats (TFC DAM)

Proyecto individual de Yeray Morán Martín (CFGS DAM, IES Fray Diego Tadeo González, curso 2026-27).
Entrega: 4 de diciembre de 2026. Defensa: 10 u 11 de diciembre de 2026.

## Forma de trabajo

- Responder en español y explicar cada cambio para que el alumno pueda defenderlo.
- Por cada funcionalidad: qué se va a hacer y por qué, qué archivos cambian, cómo se prueba y qué queda pendiente.
- Reproducir un problema antes de corregirlo y no dar nada por terminado sin ejecutarlo.
- No inventar datos, pruebas, capturas ni resultados. Una estadística que falta es NULL y se muestra «N/D», nunca 0.
- Las predicciones solo usan datos anteriores a la fecha del partido.
- La documentación distingue terminado, parcial, pendiente y descartado.

## Estilo de código

El alumno tiene que poder explicar todo el código en la defensa, así que:

- Comentarios en español: Javadoc en cada clase y método público y comentarios del porqué en lo que no sea evidente.
- Lo visto en el ciclo: clases, if/for, colecciones, excepciones y JDBC con PreparedStatement. Records, lambdas y
  streams sencillos, explicados la primera vez.
- Una instrucción por línea, llaves siempre, métodos cortos con nombres en español y sin librerías innecesarias.
- Después de cada cambio, explicar el código y proponer una pregunta de comprobación.

## Git

- `main` siempre estable. Cada cambio en su rama (`feat/`, `fix/`, `docs/`, `chore/`), fusionada con `--no-ff`
  cuando pasan las pruebas.
- Commits convencionales en español. Commits y push solo a petición del alumno, que revisa cada cambio.
- No reescribir el historial, no forzar el push y no subir credenciales ni los CSV de `data/`.
- Pedir aprobación antes de fusionar o de cualquier acción destructiva.
- El uso de IA se declara en la memoria.

## Tecnología y arquitectura

Java 21 · JavaFX 21 · Maven (`mvnw.cmd`) · MySQL · JDBC · Commons CSV · JUnit 5 · GitHub Actions.

- Ejecutar: configuración **LaLiga App** o `.\mvnw.cmd javafx:run`. Pruebas: `.\mvnw.cmd clean test`.
- Conexión: variables de entorno `LALIGA_DB_URL`, `LALIGA_DB_USER`, `LALIGA_DB_PASSWORD` o `laliga.properties`.
- Capas: `ui` → `service` → `repository` → MySQL; `importer` descarga y lee los datos; `model` son records.

## Documentos clave

`docs/ESTADO_Y_PLAN.md` · `docs/MATRIZ_RUBRICA.md` · `docs/INCIDENCIAS.md` · `docs/FUENTES_Y_PRUEBAS.md`
