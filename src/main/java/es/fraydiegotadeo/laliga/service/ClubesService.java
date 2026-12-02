package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.importer.ClienteApiCalendario;
import es.fraydiegotadeo.laliga.importer.ClienteFootballData;
import es.fraydiegotadeo.laliga.model.FichaClub;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Escudos y datos de los clubes (capa service).
 *
 * Se descargan de internet y se guardan en la carpeta data/, que no se sube a GitHub: los escudos son
 * marcas de los clubes y no se redistribuyen con el código. Una vez descargados, la aplicación los usa
 * aunque no haya internet.
 * - data/clubes.json: la respuesta de football-data.org con los equipos de la temporada en curso.
 * - data/clubes_2025.json...: lo mismo de las temporadas pasadas que da el plan gratuito (desde la 2023/24).
 * - data/escudos/Ath_Madrid.png: un PNG por equipo (nombre de Football-Data con "_" en vez de espacios).
 *
 * football-data.org no tiene los equipos que bajaron antes de 2023 (Logroñés, Compostela, Zaragoza...).
 * Sus escudos se descargan de TheSportsDB, otra web gratuita (INC-13).
 */
public final class ClubesService {

    private static final Path CARPETA_DATOS = Path.of("data");
    private static final Path ARCHIVO_CLUBES = CARPETA_DATOS.resolve("clubes.json");
    private static final Path CARPETA_ESCUDOS = CARPETA_DATOS.resolve("escudos");

    /** Temporadas pasadas que se piden a football-data.org. Más antiguas el plan gratuito responde 403. */
    private static final int TEMPORADAS_PASADAS = 3;

    /**
     * Escudo en TheSportsDB de cada equipo que football-data.org no da. Las direcciones se buscaron una
     * vez a mano en su API (searchteams.php) y se guardan aquí, así la aplicación solo descarga las 19
     * imágenes: la API de TheSportsDB corta con el error 429 si se le hacen muchas peticiones seguidas.
     */
    private static final Map<String, String> ESCUDOS_THESPORTSDB = new HashMap<>();

    static {
        String base = "https://r2.thesportsdb.com/images/media/team/badge/";
        ESCUDOS_THESPORTSDB.put("Albacete", base + "17oqja1616436316.png");
        ESCUDOS_THESPORTSDB.put("Compostela", base + "yo58ie1690065450.png");
        ESCUDOS_THESPORTSDB.put("Cordoba", base + "ttyyvy1473503827.png");
        ESCUDOS_THESPORTSDB.put("Eibar", base + "hccive1680933599.png");
        ESCUDOS_THESPORTSDB.put("Extremadura", base + "ye7j261736043777.png");
        ESCUDOS_THESPORTSDB.put("Gimnastic", base + "tpytry1447591259.png");
        ESCUDOS_THESPORTSDB.put("Hercules", base + "3evl161711252098.png");
        ESCUDOS_THESPORTSDB.put("Huesca", base + "tuxusx1447590509.png");
        ESCUDOS_THESPORTSDB.put("Lerida", base + "1jz6jv1579959374.png");
        ESCUDOS_THESPORTSDB.put("Logrones", base + "k64thp1732833216.png");
        ESCUDOS_THESPORTSDB.put("Merida", base + "x2o62u1718211663.png");
        ESCUDOS_THESPORTSDB.put("Murcia", base + "zoo96h1747995489.png");
        ESCUDOS_THESPORTSDB.put("Numancia", base + "csil0b1535206624.png");
        ESCUDOS_THESPORTSDB.put("Recreativo", base + "s2pii11626207918.png");
        ESCUDOS_THESPORTSDB.put("Salamanca", base + "ea70171579897018.png");
        ESCUDOS_THESPORTSDB.put("Sp Gijon", base + "xxrtqx1473503054.png");
        ESCUDOS_THESPORTSDB.put("Tenerife", base + "utuqys1420503958.png");
        ESCUDOS_THESPORTSDB.put("Xerez", base + "cxpzkp1511516976.png");
        ESCUDOS_THESPORTSDB.put("Zaragoza", base + "sxpwxs1473503702.png");
    }

    /**
     * Clubes que desaparecieron: TheSportsDB solo tiene el del club que se fundó después en la misma
     * ciudad (SD Logroñés en 2009, Lleida Esportiu en 2011...), así que su escudo no es el original.
     * La ficha del equipo lo avisa para no hacerlo pasar por el escudo de entonces.
     */
    private static final List<String> ESCUDO_DE_HEREDERO = List.of(
            "Extremadura", "Lerida", "Logrones", "Merida", "Salamanca");

    private final ClienteApiCalendario api;
    private final ClienteFootballData descargas;

    /**
     * @param api       cliente de football-data.org para los datos de los clubes
     * @param descargas cliente que descarga las imágenes de los escudos
     */
    public ClubesService(ClienteApiCalendario api, ClienteFootballData descargas) {
        this.api = api;
        this.descargas = descargas;
    }

    /**
     * @param equipo nombre de Football-Data ("Ath Madrid")
     * @return archivo donde está (o estaría) su escudo
     */
    public static Path archivoEscudo(String equipo) {
        return CARPETA_ESCUDOS.resolve(equipo.replace(' ', '_') + ".png");
    }

    /**
     * @param equipo nombre de Football-Data
     * @return true si su escudo es el del club que heredó al original (el original ya no existe)
     */
    public static boolean escudoDeHeredero(String equipo) {
        return ESCUDO_DE_HEREDERO.contains(equipo);
    }

    /** @return true si el escudo de ese equipo se saca de TheSportsDB */
    public static boolean escudoDeTheSportsDb(String equipo) {
        return ESCUDOS_THESPORTSDB.containsKey(equipo);
    }

    /**
     * Descarga los datos de los clubes y los escudos que todavía no estén guardados.
     * Los escudos ya descargados no se vuelven a pedir, así no se repiten las descargas cada vez.
     *
     * @param clave   clave de football-data.org
     * @param enCurso año de inicio de la temporada en curso
     * @return cuántos escudos nuevos se han descargado
     * @throws IOException si falla la API o algún escudo no se ha podido descargar
     */
    public int actualizar(String clave, int enCurso) throws IOException {
        String json = api.clubesJson(clave);
        // Primero se comprueba que se entiende la respuesta; si no, no se sobrescribe el archivo bueno
        fichasPorEquipo(json);
        Files.createDirectories(CARPETA_ESCUDOS);
        Files.writeString(ARCHIVO_CLUBES, json, StandardCharsets.UTF_8);
        descargarTemporadasPasadas(clave, enCurso);

        Map<String, String> escudos = new HashMap<>(ESCUDOS_THESPORTSDB);
        for (FichaClub ficha : cargar().values()) {
            escudos.put(ficha.equipo(), ficha.escudoUrl());
        }
        int nuevos = 0;
        int fallidos = 0;
        for (Map.Entry<String, String> escudo : escudos.entrySet()) {
            Path archivo = archivoEscudo(escudo.getKey());
            if (Files.exists(archivo)) {
                continue;
            }
            try {
                descargas.descargar(escudo.getValue(), archivo);
                nuevos++;
            } catch (IOException error) {
                // Un escudo que falla no impide bajar los demás. Se borra lo que se haya escrito
                // para que la próxima vez se vuelva a intentar en vez de quedarse con un archivo roto.
                Files.deleteIfExists(archivo);
                fallidos++;
            }
        }
        if (fallidos > 0) {
            throw new IOException(fallidos + " escudos no se han podido descargar; se reintentará en la próxima actualización");
        }
        return nuevos;
    }

    /**
     * Guarda los equipos de las temporadas pasadas (data/clubes_2025.json...). Solo se piden una vez,
     * porque una temporada terminada ya no cambia. Si la API responde con error (403 en las temporadas
     * que no da el plan gratuito) se deja de pedir: no es un fallo, simplemente no hay más.
     */
    private void descargarTemporadasPasadas(String clave, int enCurso) throws IOException {
        for (int temporada = enCurso - 1; temporada >= enCurso - TEMPORADAS_PASADAS; temporada--) {
            Path archivo = archivoTemporada(temporada);
            if (Files.exists(archivo)) {
                continue;
            }
            String json;
            try {
                json = api.clubesJson(clave, temporada);
                fichasPorEquipo(json);
            } catch (IOException error) {
                return;
            }
            Files.writeString(archivo, json, StandardCharsets.UTF_8);
        }
    }

    private static Path archivoTemporada(int temporada) {
        return CARPETA_DATOS.resolve("clubes_" + temporada + ".json");
    }

    /**
     * Junta las fichas de la temporada en curso y de las pasadas que estén guardadas en disco.
     * Primero se leen las pasadas y al final la actual, así si un equipo está en varias se queda
     * con los datos más recientes.
     *
     * @return las fichas por nombre de equipo; vacío si aún no se han descargado
     */
    public static Map<String, FichaClub> cargar() {
        Map<String, FichaClub> fichas = new HashMap<>();
        // De la más antigua a la más reciente (2023, 2024...): la que se lee después sustituye a la anterior
        int enCurso = ActualizacionService.temporadaEnCurso(LocalDate.now());
        for (int temporada = ActualizacionService.PRIMERA_TEMPORADA; temporada < enCurso; temporada++) {
            fichas.putAll(leerArchivo(archivoTemporada(temporada)));
        }
        fichas.putAll(leerArchivo(ARCHIVO_CLUBES));
        return fichas;
    }

    /** Fichas de un archivo; vacío si no existe o está estropeado (la pantalla sale sin datos del club). */
    private static Map<String, FichaClub> leerArchivo(Path archivo) {
        if (!Files.exists(archivo)) {
            return new HashMap<>();
        }
        try {
            return fichasPorEquipo(Files.readString(archivo, StandardCharsets.UTF_8));
        } catch (IOException error) {
            return new HashMap<>();
        }
    }

    /** Lee el JSON y pone cada ficha en un mapa por nombre de equipo, para buscarla rápido. */
    private static Map<String, FichaClub> fichasPorEquipo(String json) throws IOException {
        Map<String, FichaClub> fichas = new HashMap<>();
        for (FichaClub ficha : ClienteApiCalendario.leerClubes(json)) {
            fichas.put(ficha.equipo(), ficha);
        }
        return fichas;
    }
}
