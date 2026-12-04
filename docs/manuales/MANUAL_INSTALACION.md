# Manual de instalación · LaLiga Stats

Este manual explica cómo instalar y configurar LaLiga Stats en un ordenador con Windows a partir del archivo
`LaLigaStats.zip`. Al final hay un apartado para ejecutarla desde el código fuente con IntelliJ IDEA.

## 1. Requisitos

| Elemento | Detalle |
|---|---|
| Sistema operativo | Windows 10 u 11 de 64 bits |
| Java | No hace falta instalarlo: la carpeta de la aplicación lleva su propio Java 21 |
| Base de datos | MySQL Community Server 8.0 o superior (probado con MySQL 26.10) y MySQL Workbench |
| Espacio en disco | Unos 160 MB para la carpeta de la aplicación (el ZIP ocupa unos 65 MB), más unos 6 MB de los datos que descarga (CSV y escudos) |
| Internet | Necesario la primera vez para descargar los partidos; después funciona sin conexión con los datos guardados |
| Clave de football-data.org | Opcional y gratuita. Sin ella la aplicación funciona, pero sin jornada oficial ni escudos |

Tabla: Requisitos para instalar la aplicación

## 2. Instalar MySQL

1. Descargar el instalador de MySQL Community desde <https://dev.mysql.com/downloads/>.
2. Instalar **MySQL Server** y **MySQL Workbench**.
3. Durante la instalación, elegir una contraseña para el usuario `root` y guardarla en un lugar seguro.
4. Dejar marcada la opción de arrancar MySQL como servicio de Windows, para que se inicie solo al encender el equipo.

## 3. Descomprimir la aplicación

1. Copiar `LaLigaStats.zip` en una carpeta del usuario, por ejemplo el Escritorio o Documentos.
   No usar `C:\Archivos de programa`: la aplicación guarda sus descargas en una carpeta `data` a su lado y ahí
   Windows no le deja escribir.
2. Botón derecho → **Extraer todo…** Se crea la carpeta `LaLigaStats` con este contenido:

![Contenido de la carpeta LaLigaStats](img/inst_01_carpeta.png)

*Figura 1. Carpeta de la aplicación recién descomprimida.*

| Elemento | Para qué sirve |
|---|---|
| `LaLigaStats.exe` | El programa |
| `app` y `runtime` | Las librerías de la aplicación y el Java que lleva dentro. No hay que tocarlas |
| `laliga.properties.example` | Plantilla de la configuración (paso 6) |
| `schema.sql` | El script de la base de datos (paso 4) |
| `crear_usuario.sql` | Las sentencias del usuario de la aplicación (paso 5) |

Tabla: Contenido de la carpeta LaLigaStats

## 4. Crear la base de datos

1. Abrir **MySQL Workbench** y conectarse con el usuario `root`.
2. Menú **File → Open SQL Script…** y elegir el archivo `schema.sql` de la carpeta `LaLigaStats` (paso 3).
3. Pulsar el botón del **rayo** (*Execute*). Se crea la base de datos `laliga_dam` con sus cuatro tablas.

Al conectarse, Workbench puede avisar de *Incompatible/nonstandard server version or connection protocol
detected*. Hay que pulsar **Continue Anyway**: sale porque MySQL 26.10 es más nuevo que las versiones que conoce
Workbench, y todo lo que se hace en este manual funciona igual.

![schema.sql ejecutado en MySQL Workbench](img/inst_03_workbench_schema.png)

*Figura 2. schema.sql ejecutado en MySQL Workbench.*

Abajo, en *Output*, sale una línea por sentencia. En esta captura la base de datos ya existía, por eso cada sentencia
sale con un aviso amarillo («already exists») y no cambia nada; en un ordenador nuevo salen con el símbolo verde.

## 5. Crear el usuario de la aplicación

La aplicación no entra en MySQL con `root`, sino con un usuario propio que solo puede leer y escribir datos
(principio de mínimo privilegio). Las dos sentencias están en el archivo `crear_usuario.sql` de la carpeta
`LaLigaStats`:

```sql
CREATE USER 'laliga_app'@'localhost' IDENTIFIED BY 'TU_CLAVE';
GRANT SELECT, INSERT, UPDATE, DELETE ON laliga_dam.* TO 'laliga_app'@'localhost';
```

![Sentencias del usuario de la aplicación en MySQL Workbench](img/inst_04_workbench_usuario.png)

*Figura 3. Sentencias del usuario de la aplicación en MySQL Workbench.*

En Workbench, abrirlo con **File → Open SQL Script…** (o escribir las dos líneas en una pestaña nueva, **File → New
Query Tab**), cambiar `TU_CLAVE` por una contraseña y ejecutarlo con el rayo. La captura está tomada antes de
ejecutarlas.

> **Importante:** no dejar `TU_CLAVE` tal cual. Si la contraseña de MySQL no coincide con la que se configura en el
> paso 6, la aplicación no puede entrar (incidencia INC-06).

Este usuario no puede crear ni borrar tablas. Por eso la base de datos se crea a mano en el paso 4 y no la crea la
aplicación.

## 6. Configurar la conexión

La aplicación busca los datos de conexión en este orden: primero en variables de entorno de Windows y, si no las
encuentra, en el archivo `laliga.properties`. Basta con usar **una** de las dos formas.

### Opción A: archivo `laliga.properties` (la más sencilla)

1. En la carpeta `LaLigaStats`, copiar `laliga.properties.example` y llamar a la copia `laliga.properties`.
   Para ver las extensiones en el Explorador: menú **Ver → Mostrar → Extensiones de nombre de archivo**.
2. Abrirlo con el Bloc de notas y poner la contraseña del paso 5:

```properties
url=jdbc:mysql://localhost:3306/laliga_dam?serverTimezone=Europe/Madrid
usuario=laliga_app
password=CAMBIAR_POR_TU_CLAVE

# Opcional: clave gratuita de https://www.football-data.org
api.clave=
```

### Opción B: variables de entorno

En **Configuración → Sistema → Información → Configuración avanzada del sistema → Variables de entorno**, crear en
*Variables de usuario*:

| Variable | Valor |
|---|---|
| `LALIGA_DB_USER` | `laliga_app` |
| `LALIGA_DB_PASSWORD` | la contraseña del paso 5 |
| `LALIGA_DB_URL` | opcional; por defecto `jdbc:mysql://localhost:3306/laliga_dam?serverTimezone=Europe/Madrid` |
| `LALIGA_API_KEY` | opcional, la clave de football-data.org |

Tabla: Variables de entorno de la conexión

Las variables nuevas solo las ven los programas que se abren después de crearlas.

### Clave de football-data.org (opcional)

1. Registrarse gratis en <https://www.football-data.org/client/register>. La clave llega por correo.
2. Ponerla en `api.clave=` del archivo o en la variable `LALIGA_API_KEY`.

Con la clave, la aplicación descarga la jornada oficial de cada partido (desde la 2023/24), la próxima jornada en cuanto
se publica y los escudos y datos de los clubes. La clave es personal: no se escribe en el código ni se sube a GitHub.

## 7. Primer arranque

1. Abrir `LaLigaStats.exe` con doble clic.
2. Si Windows muestra el aviso *«Windows protegió su PC»* (pasa con programas descargados que no están firmados),
   pulsar **Más información → Ejecutar de todas formas**.
3. La primera vez la aplicación descarga todas las temporadas desde la 1993/94 y las guarda en MySQL. Puede tardar unos
   minutos; abajo a la izquierda se ve el estado de la descarga. Cuando termina, el estado pasa a
   «Datos al día · último partido …».

A partir de ahí, cada vez que se abre solo descarga los partidos nuevos, sin repetir los que ya tiene.

## 8. Problemas frecuentes

| Qué aparece | Causa | Solución |
|---|---|---|
| «No se puede acceder a MySQL: Falta el usuario de MySQL…» (figura 4) | No existe `laliga.properties` junto al `.exe` ni la variable `LALIGA_DB_USER` | Hacer el paso 6. Comprobar que el archivo se llama `laliga.properties` y no `laliga.properties.txt` |
| «No se puede acceder a MySQL: …» o «No se han podido actualizar los datos: …» seguido de *Access denied for user 'laliga_app'* | La contraseña configurada no es la del usuario de MySQL | Revisar el paso 5 y el paso 6 (que no se haya quedado `TU_CLAVE`) |
| El mismo aviso seguido de *Unknown database 'laliga_dam'* | No se ejecutó `schema.sql` | Hacer el paso 4 |
| El mismo aviso con un error de comunicación (*Communications link failure*) | El servicio de MySQL está parado | Abrir **Servicios** de Windows y arrancar el servicio de MySQL |
| «No se ha podido calcular la predicción: no hay conexión a internet y todavía no hay ningún calendario guardado» | Se ha abierto sin internet antes de haber descargado nunca el calendario | Abrirla una vez con internet; después funciona sin conexión con el calendario guardado |
| «Sin conexión con Football-Data: se usan los datos guardados» | No hay internet | La aplicación sigue con los datos guardados; al volver la conexión, pulsar **Actualizar datos** |
| Los equipos salen con un círculo con sus iniciales | No hay clave de football-data.org o no se pudo descargar el escudo | Configurar la clave (paso 6) y pulsar **Actualizar datos** |

Tabla: Problemas frecuentes y su solución

![Aviso cuando falta la configuración](img/inst_02_error_sin_configurar.png)

*Figura 4. Aviso al abrir la aplicación sin haber configurado la conexión.*

## 9. Desinstalar

1. Borrar la carpeta `LaLigaStats`. Con ella se borran también la configuración y los datos descargados (`data`).
2. Opcional: en Workbench, borrar la base de datos y el usuario:

```sql
DROP DATABASE laliga_dam;
DROP USER 'laliga_app'@'localhost';
```

## 10. Ejecutar desde el código fuente (desarrolladores)

1. Instalar el **JDK 21** e **IntelliJ IDEA**. No hace falta instalar Maven: el proyecto trae `mvnw.cmd`.
2. Clonar el repositorio: `git clone https://github.com/yeraymoraan/estadisticas-laliga-dam.git`.
3. Hacer los pasos 2, 4, 5 y 6 de este manual. Los scripts `schema.sql` y `crear_usuario.sql` están en la carpeta
   `sql` del proyecto, y el archivo `laliga.properties` va en la carpeta del proyecto.
4. Abrir la carpeta en IntelliJ como proyecto Maven y ejecutar la configuración **LaLiga App** (clase `Launcher`),
   o en la terminal `.\mvnw.cmd javafx:run`.
5. Pruebas: configuración **Tests (mvn clean test)** o `.\mvnw.cmd clean test`.
6. Crear el ejecutable y el ZIP: `powershell -ExecutionPolicy Bypass -File empaquetar.ps1`. El resultado queda en
   `target\dist\` (se borra con `mvnw clean`).
