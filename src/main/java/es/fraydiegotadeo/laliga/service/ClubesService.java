package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.importer.ClienteApiCalendario;
import es.fraydiegotadeo.laliga.importer.ClienteFootballData;
import es.fraydiegotadeo.laliga.model.FichaClub;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Escudos y datos de los clubes (capa service).
 *
 * Se descargan de football-data.org y se guardan en la carpeta data/, que no se sube a GitHub: los
 * escudos son marcas de los clubes y no se redistribuyen con el código. Una vez descargados, la
 * aplicación los usa aunque no haya internet.
 * - data/clubes.json: la respuesta de la API con los datos de los equipos.
 * - data/escudos/Ath_Madrid.png: un PNG por equipo (nombre de Football-Data con "_" en vez de espacios).
 */
public final class ClubesService {

    private static final Path ARCHIVO_CLUBES = Path.of("data", "clubes.json");
    private static final Path CARPETA_ESCUDOS = Path.of("data", "escudos");

    private final ClienteApiCalendario api;
    private final ClienteFootballData descargas;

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
     * Descarga los datos de los clubes y los escudos que todavía no estén guardados.
     * Los escudos ya descargados no se vuelven a pedir, así no se repiten 20 descargas cada vez.
     *
     * @param clave clave de football-data.org
     * @return cuántos escudos nuevos se han descargado
     * @throws IOException si falla la API o alguna descarga
     */
    public int actualizar(String clave) throws IOException {
        String json = api.clubesJson(clave);
        // Primero se comprueba que se entiende la respuesta; si no, no se sobrescribe el archivo bueno
        Map<String, FichaClub> fichas = fichasPorEquipo(json);
        Files.createDirectories(CARPETA_ESCUDOS);
        Files.writeString(ARCHIVO_CLUBES, json, StandardCharsets.UTF_8);

        int nuevos = 0;
        for (FichaClub ficha : fichas.values()) {
            Path archivo = archivoEscudo(ficha.equipo());
            if (!Files.exists(archivo)) {
                descargas.descargar(ficha.escudoUrl(), archivo);
                nuevos++;
            }
        }
        return nuevos;
    }

    /**
     * @return las fichas guardadas en disco por nombre de equipo; vacío si aún no se han descargado
     */
    public static Map<String, FichaClub> cargar() {
        if (!Files.exists(ARCHIVO_CLUBES)) {
            return new HashMap<>();
        }
        try {
            return fichasPorEquipo(Files.readString(ARCHIVO_CLUBES, StandardCharsets.UTF_8));
        } catch (IOException error) {
            // Un archivo estropeado se trata como si no existiera: la pantalla sale sin datos del club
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
