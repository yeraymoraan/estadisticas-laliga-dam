package es.fraydiegotadeo.laliga.importer;

import es.fraydiegotadeo.laliga.model.FichaClub;
import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del cliente de football-data.org con respuestas JSON escritas a mano,
 * así no hace falta conexión ni clave para ejecutarlas.
 */
class ClienteApiCalendarioTest {

    @Test
    void seQuedaConLaJornadaMasProximaYTraduceLosNombres() throws Exception {
        // Dos partidos de la jornada 15 (desordenados) y uno de la 16, que no se debe devolver
        String json = """
                {"matches": [
                  {"utcDate": "2026-12-07T20:00:00Z", "matchday": 15,
                   "homeTeam": {"name": "Club Atlético de Madrid"}, "awayTeam": {"name": "Real Betis Balompié"}},
                  {"utcDate": "2026-12-13T15:15:00Z", "matchday": 16,
                   "homeTeam": {"name": "FC Barcelona"}, "awayTeam": {"name": "Real Madrid CF"}},
                  {"utcDate": "2026-12-05T13:00:00Z", "matchday": 15,
                   "homeTeam": {"name": "Athletic Club"}, "awayTeam": {"name": "Real Madrid CF"}}
                ]}
                """;

        ClienteApiCalendario.ProximaJornada jornada = ClienteApiCalendario.leerJornada(json);

        assertEquals(15, jornada.numero());
        assertEquals(2, jornada.partidos().size());
        // Ordenados por fecha: primero el del día 5
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 5), "Ath Bilbao", "Real Madrid", 15),
                jornada.partidos().get(0));
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 7), "Ath Madrid", "Betis", 15),
                jornada.partidos().get(1));
    }

    @Test
    void incluyeLosPartidosDeOtrasJornadasQueSeJueganEsaSemana() throws Exception {
        // Caso real de la semana del 30/11/2026: dos partidos de la jornada 23 adelantados al miércoles 2/12,
        // la jornada 15 del viernes 4 al lunes 7 y el aplazado de la jornada 8 el miércoles 9.
        // Se ponen 6 partidos de la 15 para que tenga más de la mitad pendientes.
        StringBuilder json = new StringBuilder("{\"matches\": [");
        json.append(partidoJson("2026-12-02T20:00:00Z", 23, "Real Sociedad de Fútbol", "Real Madrid CF")).append(",");
        json.append(partidoJson("2026-12-02T20:00:00Z", 23, "FC Barcelona", "Club Atlético de Madrid")).append(",");
        json.append(partidoJson("2026-12-04T20:00:00Z", 15, "Deportivo Alavés", "RCD Espanyol de Barcelona")).append(",");
        json.append(partidoJson("2026-12-05T15:15:00Z", 15, "Villarreal CF", "Real Sociedad de Fútbol")).append(",");
        json.append(partidoJson("2026-12-05T20:00:00Z", 15, "FC Barcelona", "RC Celta de Vigo")).append(",");
        json.append(partidoJson("2026-12-06T17:30:00Z", 15, "Athletic Club", "Real Madrid CF")).append(",");
        json.append(partidoJson("2026-12-06T20:00:00Z", 15, "Club Atlético de Madrid", "Real Betis Balompié")).append(",");
        json.append(partidoJson("2026-12-07T20:00:00Z", 15, "Sevilla FC", "Málaga CF")).append(",");
        json.append(partidoJson("2026-12-09T19:00:00Z", 8, "Rayo Vallecano de Madrid", "Athletic Club"));
        json.append("]}");

        ClienteApiCalendario.ProximaJornada jornada = ClienteApiCalendario.leerJornada(json.toString());

        assertEquals(15, jornada.numero());
        // Los 6 de la jornada 15 (con el del lunes) y los 2 adelantados del miércoles; el del día 9 no
        assertEquals(8, jornada.partidos().size());
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 2), "Sociedad", "Real Madrid", 23),
                jornada.partidos().get(0));
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 7), "Sevilla", "Malaga", 15),
                jornada.partidos().get(7));
    }

    @Test
    void leeLaJornadaOficialDeCadaPartidoDeLaTemporada() throws Exception {
        String json = "{\"matches\": [" + partidoJson("2026-08-15T19:30:00Z", 1, "Deportivo Alavés", "Getafe CF")
                + "," + partidoJson("2026-12-02T20:00:00Z", 23, "FC Barcelona", "Club Atlético de Madrid") + "]}";

        Map<String, Integer> jornadas = ClienteApiCalendario.leerJornadasTemporada(json);

        assertEquals(2, jornadas.size());
        assertEquals(1, jornadas.get("Alaves|Getafe"));
        assertEquals(23, jornadas.get("Barcelona|Ath Madrid"));
    }

    @Test
    void unPartidoAplazadoSueltoNoCuentaComoJornada() {
        // Caso real del 30/11/2026: jornada 8 con 1 partido aplazado, la 14 con 1 por jugar
        // y la 15 entera (10). La próxima jornada es la 15.
        TreeMap<Integer, Integer> pendientes = new TreeMap<>(Map.of(8, 1, 14, 1, 15, 10, 16, 10));
        assertEquals(15, ClienteApiCalendario.elegirJornada(pendientes));

        // Una jornada con un aplazado (9 de 10 pendientes) sigue siendo la próxima
        assertEquals(15, ClienteApiCalendario.elegirJornada(new TreeMap<>(Map.of(15, 9, 16, 10))));
        // Final de temporada: solo quedan partidos sueltos → la más baja
        assertEquals(37, ClienteApiCalendario.elegirJornada(new TreeMap<>(Map.of(37, 1, 38, 2))));
        assertEquals(-1, ClienteApiCalendario.elegirJornada(new TreeMap<>()));
    }

    @Test
    void elDiaSeCalculaConLaHoraDeEspana() {
        // Las 23:00 en UTC del día 6 son la 1:00 del día 7 en España (en invierno, UTC+1)
        assertEquals(LocalDate.of(2026, 12, 7), ClienteApiCalendario.diaEnEspana("2026-12-06T23:00:00Z"));
        assertEquals(LocalDate.of(2026, 12, 6), ClienteApiCalendario.diaEnEspana("2026-12-06T22:59:00Z"));
    }

    @Test
    void sinPartidosPendientesDevuelveListaVacia() throws Exception {
        assertTrue(ClienteApiCalendario.leerJornada("{\"matches\": []}").partidos().isEmpty());
    }

    @Test
    void leeLosDatosDeLosClubes() throws Exception {
        // El segundo equipo no trae fundación ni colores: deben quedar a null (no disponible), no 0 ni ""
        String json = """
                {"teams": [
                  {"name": "Club Atlético de Madrid", "crest": "https://crests.football-data.org/78.png",
                   "founded": 1903, "venue": "Estadio Metropolitano", "clubColors": "Red / White / Blue"},
                  {"name": "Elche CF", "crest": "https://crests.football-data.org/285.png",
                   "founded": null, "venue": "Estadio Manuel Martínez Valero", "clubColors": ""}
                ]}
                """;

        List<FichaClub> clubes = ClienteApiCalendario.leerClubes(json);

        assertEquals(2, clubes.size());
        assertEquals(new FichaClub("Ath Madrid", "https://crests.football-data.org/78.png", 1903,
                "Estadio Metropolitano", "Red / White / Blue"), clubes.get(0));
        assertEquals("Elche", clubes.get(1).equipo());
        assertNull(clubes.get(1).fundado());
        assertNull(clubes.get(1).colores());
    }

    @Test
    void traduceLosEquiposDeTemporadasPasadas() throws Exception {
        // Equipos de la 2023/24 que ya no están en Primera: antes no estaban traducidos y la temporada no se leía
        String json = """
                {"teams": [
                  {"name": "Cádiz CF", "crest": "https://crests.football-data.org/264.png"},
                  {"name": "UD Almería", "crest": "https://crests.football-data.org/267.png"},
                  {"name": "Granada CF", "crest": "https://crests.football-data.org/83.png"}
                ]}
                """;

        List<FichaClub> clubes = ClienteApiCalendario.leerClubes(json);

        assertEquals("Cadiz", clubes.get(0).equipo());
        assertEquals("Almeria", clubes.get(1).equipo());
        assertEquals("Granada", clubes.get(2).equipo());
    }

    /** Un partido en el formato de la API, para no repetir el JSON en cada prueba. */
    private static String partidoJson(String fechaUtc, int jornada, String local, String visitante) {
        return "{\"utcDate\": \"" + fechaUtc + "\", \"matchday\": " + jornada
                + ", \"homeTeam\": {\"name\": \"" + local + "\"}, \"awayTeam\": {\"name\": \"" + visitante + "\"}}";
    }

    @Test
    void avisaSiFaltaUnCampoOUnEquipoNoEstaTraducido() {
        String sinJornada = """
                {"matches": [{"utcDate": "2026-12-05T13:00:00Z",
                  "homeTeam": {"name": "Athletic Club"}, "awayTeam": {"name": "Real Madrid CF"}}]}
                """;
        String equipoNuevo = """
                {"matches": [{"utcDate": "2026-12-05T13:00:00Z", "matchday": 15,
                  "homeTeam": {"name": "Equipo Inventado CF"}, "awayTeam": {"name": "Real Madrid CF"}}]}
                """;

        assertThrows(IOException.class, () -> ClienteApiCalendario.leerJornada(sinJornada));
        assertThrows(IOException.class, () -> ClienteApiCalendario.leerJornada(equipoNuevo));
    }
}
