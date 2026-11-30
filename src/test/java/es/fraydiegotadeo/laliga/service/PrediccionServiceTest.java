package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Comprueba cuándo se considera que la jornada del calendario ya se ha jugado entera. */
class PrediccionServiceTest {

    private static final LocalDate DIA = LocalDate.of(2026, 11, 29);

    @Test
    void laJornadaEstaJugadaSoloSiTodosSusPartidosTienenResultado() {
        List<PartidoPendiente> calendario = List.of(
                new PartidoPendiente(DIA, "Celta", "Villarreal"),
                new PartidoPendiente(DIA.plusDays(1), "Espanol", "Getafe"));
        PartidoVista celtaVillarreal = new PartidoVista(DIA, "Celta", "Villarreal", 1, 2,
                null, null, null, null, null, null, null, null, null, null, null, null);

        // Falta el Espanyol - Getafe: todavía no se pide la jornada siguiente
        assertFalse(PrediccionService.todosJugados(calendario, Map.of("Celta|Villarreal", celtaVillarreal)));
        // Con los dos jugados, sí
        assertTrue(PrediccionService.todosJugados(calendario,
                Map.of("Celta|Villarreal", celtaVillarreal, "Espanol|Getafe", celtaVillarreal)));
        // Un calendario vacío también cuenta como jugado
        assertTrue(PrediccionService.todosJugados(List.of(), Map.of()));
    }
}
