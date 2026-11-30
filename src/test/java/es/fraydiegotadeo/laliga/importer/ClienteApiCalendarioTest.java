package es.fraydiegotadeo.laliga.importer;

import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

        List<PartidoPendiente> jornada = ClienteApiCalendario.leerJornada(json);

        assertEquals(2, jornada.size());
        // Ordenados por fecha: primero el del día 5
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 5), "Ath Bilbao", "Real Madrid"), jornada.get(0));
        assertEquals(new PartidoPendiente(LocalDate.of(2026, 12, 7), "Ath Madrid", "Betis"), jornada.get(1));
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
        assertTrue(ClienteApiCalendario.leerJornada("{\"matches\": []}").isEmpty());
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
