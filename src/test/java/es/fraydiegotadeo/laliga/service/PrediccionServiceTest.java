package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Comprueba cuándo se considera que la jornada del calendario ya se ha jugado. */
class PrediccionServiceTest {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 29);

    /** Un resultado cualquiera: para estas pruebas solo importa que el partido esté jugado. */
    private static final PartidoVista JUGADO = new PartidoVista(DIA, "Celta", "Villarreal", 1, 2,
            null, null, null, null, null, null, null, null, null, null, null, null);

    @Test
    void laJornadaEstaJugadaSiTodosSusPartidosTienenResultado() {
        List<PartidoPendiente> calendario = List.of(
                new PartidoPendiente(DIA, "Celta", "Villarreal"),
                new PartidoPendiente(DIA.plusDays(1), "Espanol", "Getafe"));

        // Falta el Espanyol - Getafe: todavía no se pide la jornada siguiente
        assertFalse(PrediccionService.jornadaTerminada(calendario, Map.of("Celta|Villarreal", JUGADO)));
        // Con los dos jugados, sí
        assertTrue(PrediccionService.jornadaTerminada(calendario,
                Map.of("Celta|Villarreal", JUGADO, "Espanol|Getafe", JUGADO)));
        // Un calendario vacío también cuenta como jugado
        assertTrue(PrediccionService.jornadaTerminada(List.of(), Map.of()));
    }

    @Test
    void conDosAdelantadosPendientesLaJornadaDelCsvYaEstaTerminada() {
        // Caso real del 1/12/2026 (INC-14): 10 partidos de la jornada 14 jugados y 2 de la 23 sin jugar
        List<PartidoPendiente> calendario = new ArrayList<>();
        Map<String, PartidoVista> jugados = new HashMap<>();
        for (int i = 0; i < 10; i++) {
            calendario.add(new PartidoPendiente(DIA, "Local" + i, "Visitante" + i));
            jugados.put("Local" + i + "|Visitante" + i, JUGADO);
        }
        calendario.add(new PartidoPendiente(DIA.plusDays(3), "Sociedad", "Real Madrid"));
        calendario.add(new PartidoPendiente(DIA.plusDays(3), "Barcelona", "Ath Madrid"));

        assertTrue(PrediccionService.jornadaTerminada(calendario, jugados));
    }
}
