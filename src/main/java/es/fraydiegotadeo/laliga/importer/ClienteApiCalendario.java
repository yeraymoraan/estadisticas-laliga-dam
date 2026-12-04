package es.fraydiegotadeo.laliga.importer;

import es.fraydiegotadeo.laliga.model.FichaClub;
import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Cliente de la API REST de football-data.org. Se usa para el calendario de la próxima jornada, la jornada
 * oficial de cada partido y los datos de los clubes (escudo, fundación, estadio y colores).
 *
 * El calendario de football-data.co.uk (fixtures.csv) tarda unos días en publicar la jornada siguiente
 * (INC-10). Esta API tiene el calendario completo de la temporada. Su plan gratuito pide una clave
 * personal, que se manda en la cabecera X-Auth-Token de cada petición y permite 10 peticiones por minuto.
 *
 * La respuesta es JSON. Se lee con la librería org.json: JSONObject es un objeto {"clave": valor}
 * y JSONArray una lista [ ... ].
 */
public final class ClienteApiCalendario {

    /** Todos los partidos de la temporada en curso de LaLiga (código PD, "Primera División"). */
    private static final String URL_TEMPORADA = "https://api.football-data.org/v4/competitions/PD/matches";

    /**
     * Solo los que todavía no se han jugado.
     * SCHEDULED = con jornada pero sin hora confirmada; TIMED = con hora confirmada.
     */
    private static final String URL_PENDIENTES = URL_TEMPORADA + "?status=SCHEDULED,TIMED";

    /** Equipos de la temporada en curso con su escudo y sus datos. Con "?season=2024" da los de otra temporada. */
    private static final String URL_EQUIPOS = "https://api.football-data.org/v4/competitions/PD/teams";

    /**
     * Próxima jornada.
     *
     * @param numero   jornada oficial que toca (la 15, por ejemplo)
     * @param partidos sus partidos y los de otras jornadas que se juegan antes de que termine
     *                 (adelantados o aplazados), ordenados por fecha
     */
    public record ProximaJornada(int numero, List<PartidoPendiente> partidos) {
    }

    /** Con 20 equipos cada jornada tiene 10 partidos. */
    private static final int PARTIDOS_POR_JORNADA = 10;

    /** La API da las horas en UTC; el día del partido se calcula con la hora de España. */
    private static final ZoneId ZONA_ESPANA = ZoneId.of("Europe/Madrid");

    /** Nombre en la API → nombre en los CSV de Football-Data, que es el que se guarda en MySQL. */
    private static final Map<String, String> NOMBRES = new HashMap<>();

    static {
        NOMBRES.put("Athletic Club", "Ath Bilbao");
        NOMBRES.put("CA Osasuna", "Osasuna");
        NOMBRES.put("Cádiz CF", "Cadiz");
        NOMBRES.put("CD Leganés", "Leganes");
        NOMBRES.put("Club Atlético de Madrid", "Ath Madrid");
        NOMBRES.put("Deportivo Alavés", "Alaves");
        NOMBRES.put("Elche CF", "Elche");
        NOMBRES.put("FC Barcelona", "Barcelona");
        NOMBRES.put("Getafe CF", "Getafe");
        NOMBRES.put("Girona FC", "Girona");
        NOMBRES.put("Granada CF", "Granada");
        NOMBRES.put("Levante UD", "Levante");
        NOMBRES.put("Málaga CF", "Malaga");
        NOMBRES.put("RC Celta de Vigo", "Celta");
        NOMBRES.put("RC Deportivo La Coruña", "La Coruna");
        NOMBRES.put("RCD Espanyol de Barcelona", "Espanol");
        NOMBRES.put("RCD Mallorca", "Mallorca");
        NOMBRES.put("Rayo Vallecano de Madrid", "Vallecano");
        NOMBRES.put("Real Betis Balompié", "Betis");
        NOMBRES.put("Real Madrid CF", "Real Madrid");
        NOMBRES.put("Real Oviedo", "Oviedo");
        NOMBRES.put("Real Racing Club de Santander", "Santander");
        NOMBRES.put("Real Sociedad de Fútbol", "Sociedad");
        NOMBRES.put("Real Valladolid CF", "Valladolid");
        NOMBRES.put("Sevilla FC", "Sevilla");
        NOMBRES.put("UD Almería", "Almeria");
        NOMBRES.put("UD Las Palmas", "Las Palmas");
        NOMBRES.put("Valencia CF", "Valencia");
        NOMBRES.put("Villarreal CF", "Villarreal");
    }

    private final HttpClient cliente = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    /**
     * Pide a la API los partidos pendientes y devuelve los de la jornada más próxima.
     *
     * @param clave clave personal de football-data.org
     * @return la próxima jornada
     * @throws IOException si no hay conexión, la clave no es válida o la respuesta no se entiende
     */
    public ProximaJornada proximaJornada(String clave) throws IOException {
        return leerJornada(pedir(URL_PENDIENTES, clave));
    }

    /**
     * Pide a la API todos los partidos de la temporada en curso con su jornada oficial.
     * Sirve para que la pantalla Partidos no tenga que adivinar la jornada (partidos adelantados o aplazados).
     *
     * @return mapa "local|visitante" (nombres de Football-Data) → jornada oficial
     * @throws IOException si no hay conexión, la clave no es válida o la respuesta no se entiende
     */
    public Map<String, Integer> jornadasTemporada(String clave) throws IOException {
        return leerJornadasTemporada(pedir(URL_TEMPORADA, clave));
    }

    /**
     * Igual que jornadasTemporada, pero de una temporada pasada. El plan gratuito solo da las últimas
     * (en 2026, desde la 2023/24); con una más antigua la API responde 403 y se lanza IOException.
     *
     * @param temporada año de inicio (2024 = temporada 2024/25)
     */
    public Map<String, Integer> jornadasTemporada(String clave, int temporada) throws IOException {
        return leerJornadasTemporada(pedir(URL_TEMPORADA + "?season=" + temporada, clave));
    }

    /**
     * Pide a la API los equipos de la temporada en curso.
     *
     * @return el texto JSON tal cual, para guardarlo en disco y poder leerlo sin conexión (leerClubes)
     */
    public String clubesJson(String clave) throws IOException {
        return pedir(URL_EQUIPOS, clave);
    }

    /**
     * Igual que clubesJson, pero de una temporada pasada. Así se consiguen los escudos de los equipos que
     * ya han bajado. El plan gratuito solo deja pedir las últimas temporadas (en 2026, desde la 2023/24);
     * con una más antigua la API responde 403 y se lanza IOException.
     *
     * @param temporada año de inicio (2024 = temporada 2024/25)
     */
    public String clubesJson(String clave, int temporada) throws IOException {
        return pedir(URL_EQUIPOS + "?season=" + temporada, clave);
    }

    /**
     * Lee la respuesta de los equipos. Forma (solo los campos que se usan):
     * {"teams": [{"name": "Club Atlético de Madrid", "crest": "https://crests.football-data.org/78.png",
     *             "founded": 1903, "venue": "...", "clubColors": "Red / White / Blue"}, ...]}
     *
     * @return una ficha por equipo, con el nombre ya traducido al de Football-Data
     * @throws IOException si el JSON no tiene la forma esperada o aparece un equipo sin traducir
     */
    public static List<FichaClub> leerClubes(String json) throws IOException {
        try {
            JSONArray equipos = new JSONObject(json).getJSONArray("teams");
            List<FichaClub> fichas = new ArrayList<>();
            for (int i = 0; i < equipos.length(); i++) {
                JSONObject equipo = equipos.getJSONObject(i);
                // optInt / optString devuelven un valor por defecto si el campo falta o es null
                int fundado = equipo.optInt("founded", 0);
                fichas.add(new FichaClub(
                        nombreFootballData(equipo.getString("name")),
                        equipo.getString("crest"),
                        fundado == 0 ? null : fundado,
                        textoONull(equipo.optString("venue", "")),
                        textoONull(equipo.optString("clubColors", ""))));
            }
            return fichas;
        } catch (JSONException error) {
            throw new IOException("Respuesta de football-data.org inesperada: " + error.getMessage(), error);
        }
    }

    /** Un texto vacío de la API se guarda como null (dato no disponible). */
    private static String textoONull(String texto) {
        if (texto.isBlank()) {
            return null;
        }
        return texto;
    }

    /** Hace la petición GET con la clave y devuelve el texto JSON de la respuesta. */
    private String pedir(String url, String clave) throws IOException {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(url))
                .header("X-Auth-Token", clave)
                .timeout(Duration.ofSeconds(30))
                .GET()
                .build();
        HttpResponse<String> respuesta;
        try {
            respuesta = cliente.send(peticion, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IOException("Petición a la API interrumpida", error);
        } catch (IOException error) {
            // Sin internet la excepción no trae mensaje y en la pantalla salía "null" (INC-30)
            throw new IOException("no hay conexión con " + peticion.uri().getHost(), error);
        }

        int codigo = respuesta.statusCode();
        if (codigo == 400 || codigo == 403) {
            throw new IOException("football-data.org no acepta la clave (código " + codigo + ")");
        }
        if (codigo == 429) {
            throw new IOException("Demasiadas peticiones a football-data.org; hay que esperar un minuto");
        }
        if (codigo != 200) {
            throw new IOException("football-data.org ha respondido con el código " + codigo);
        }
        return respuesta.body();
    }

    /**
     * Lee la respuesta JSON y se queda con la próxima jornada: la de número más bajo que todavía tiene
     * pendientes más de la mitad de sus partidos. No vale con "la jornada más baja" porque la API también
     * devuelve partidos aplazados sueltos: el 30/11/2026 la jornada más baja pendiente era la 8, con un
     * solo partido (Rayo - Athletic, aplazado al 9/12), y se habría enseñado como si fuera toda la jornada.
     *
     * Además se añaden los partidos de otras jornadas que se juegan antes de que termine la elegida: el
     * miércoles 2/12/2026 se jugaban dos partidos de la jornada 23 (adelantados por la Supercopa) antes
     * de la jornada 15, y si no se añadieran no saldrían en la pantalla.
     * Es static y no hace ninguna petición para poder probarlo con un JSON de ejemplo.
     *
     * Forma de la respuesta (solo los campos que se usan):
     * {"matches": [{"utcDate": "2026-12-06T15:15:00Z", "matchday": 15,
     *               "homeTeam": {"name": "Getafe CF"}, "awayTeam": {"name": "Valencia CF"}}, ...]}
     *
     * @return la jornada elegida con sus partidos (sin partidos si no queda ninguno)
     * @throws IOException si el JSON no tiene la forma esperada o aparece un equipo sin traducir
     */
    static ProximaJornada leerJornada(String json) throws IOException {
        try {
            JSONArray partidos = new JSONObject(json).getJSONArray("matches");

            // 1.ª pasada: cuántos partidos pendientes tiene cada jornada.
            // TreeMap guarda las claves ordenadas, así se recorren las jornadas de menor a mayor.
            TreeMap<Integer, Integer> pendientesPorJornada = new TreeMap<>();
            for (int i = 0; i < partidos.length(); i++) {
                int numero = partidos.getJSONObject(i).getInt("matchday");
                // merge: si la jornada aún no está en el mapa guarda 1; si ya está, le suma 1
                pendientesPorJornada.merge(numero, 1, Integer::sum);
            }
            int jornada = elegirJornada(pendientesPorJornada);

            // 2.ª pasada: el último día de esa jornada
            LocalDate ultimoDia = null;
            for (int i = 0; i < partidos.length(); i++) {
                JSONObject partido = partidos.getJSONObject(i);
                LocalDate dia = diaEnEspana(partido.getString("utcDate"));
                if (partido.getInt("matchday") == jornada && (ultimoDia == null || dia.isAfter(ultimoDia))) {
                    ultimoDia = dia;
                }
            }

            // 3.ª pasada: los partidos de la jornada y los de otras jornadas que se juegan hasta ese día
            List<PartidoPendiente> resultado = new ArrayList<>();
            for (int i = 0; i < partidos.length(); i++) {
                JSONObject partido = partidos.getJSONObject(i);
                int numero = partido.getInt("matchday");
                LocalDate dia = diaEnEspana(partido.getString("utcDate"));
                if (numero == jornada || !dia.isAfter(ultimoDia)) {
                    resultado.add(new PartidoPendiente(dia,
                            nombreFootballData(partido.getJSONObject("homeTeam").getString("name")),
                            nombreFootballData(partido.getJSONObject("awayTeam").getString("name")),
                            numero));
                }
            }
            resultado.sort(Comparator.comparing(PartidoPendiente::fecha));
            return new ProximaJornada(jornada, resultado);
        } catch (JSONException | DateTimeParseException error) {
            // org.json lanza JSONException si falta un campo o no es del tipo esperado
            throw new IOException("Respuesta de football-data.org inesperada: " + error.getMessage(), error);
        }
    }

    /**
     * Lee la respuesta con todos los partidos de la temporada (jugados y por jugar).
     *
     * @return mapa "local|visitante" → jornada oficial. Cada pareja juega una sola vez en cada campo,
     *         así que "local|visitante" identifica el partido igual que la clave única de MySQL.
     * @throws IOException si el JSON no tiene la forma esperada o aparece un equipo sin traducir
     */
    static Map<String, Integer> leerJornadasTemporada(String json) throws IOException {
        try {
            JSONArray partidos = new JSONObject(json).getJSONArray("matches");
            Map<String, Integer> jornadas = new HashMap<>();
            for (int i = 0; i < partidos.length(); i++) {
                JSONObject partido = partidos.getJSONObject(i);
                String local = nombreFootballData(partido.getJSONObject("homeTeam").getString("name"));
                String visitante = nombreFootballData(partido.getJSONObject("awayTeam").getString("name"));
                jornadas.put(local + "|" + visitante, partido.getInt("matchday"));
            }
            return jornadas;
        } catch (JSONException error) {
            throw new IOException("Respuesta de football-data.org inesperada: " + error.getMessage(), error);
        }
    }

    /**
     * @param pendientesPorJornada número de jornada → partidos que le quedan, ordenado de menor a mayor
     * @return la primera jornada con más de la mitad de sus partidos pendientes; si no hay ninguna
     *         (final de temporada con partidos sueltos), la más baja; -1 si no queda ningún partido
     */
    static int elegirJornada(TreeMap<Integer, Integer> pendientesPorJornada) {
        for (Map.Entry<Integer, Integer> entrada : pendientesPorJornada.entrySet()) {
            if (entrada.getValue() > PARTIDOS_POR_JORNADA / 2) {
                return entrada.getKey();
            }
        }
        if (pendientesPorJornada.isEmpty()) {
            return -1;
        }
        return pendientesPorJornada.firstKey();
    }

    /** "2026-12-06T23:00:00Z" (UTC) → 7 de diciembre, porque en España ya es la 1 de la madrugada. */
    static LocalDate diaEnEspana(String fechaUtc) {
        return Instant.parse(fechaUtc).atZone(ZONA_ESPANA).toLocalDate();
    }

    /**
     * @return el nombre que usan los CSV de Football-Data
     * @throws IOException si el equipo no está en la tabla: así se ve el problema en vez de
     *                     predecir un partido con un equipo que el modelo no conoce
     */
    static String nombreFootballData(String nombreApi) throws IOException {
        String nombre = NOMBRES.get(nombreApi);
        if (nombre == null) {
            throw new IOException("Equipo de la API sin traducir: " + nombreApi);
        }
        return nombre;
    }
}
