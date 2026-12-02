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

    /** Calendario con una jornada completa de 10 partidos (Local0 - Visitante0 ... Local9 - Visitante9). */
    private static List<PartidoPendiente> jornadaCompleta() {
        List<PartidoPendiente> calendario = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            calendario.add(new PartidoPendiente(DIA, "Local" + i, "Visitante" + i));
        }
        return calendario;
    }

    /** Marca como jugados los "cuantos" primeros partidos de jornadaCompleta(). */
    private static Map<String, PartidoVista> jugados(int cuantos) {
        Map<String, PartidoVista> jugados = new HashMap<>();
        for (int i = 0; i < cuantos; i++) {
            jugados.put("Local" + i + "|Visitante" + i, JUGADO);
        }
        return jugados;
    }

    @Test
    void laJornadaEstaJugadaSiTodosSusPartidosTienenResultado() {
        // Jornada sin empezar: se enseña la del CSV
        assertFalse(PrediccionService.jornadaTerminada(jornadaCompleta(), jugados(0)));
        // Mitad y mitad todavía no cuenta como terminada (hacen falta más jugados que pendientes)
        assertFalse(PrediccionService.jornadaTerminada(jornadaCompleta(), jugados(5)));
        // Con los diez jugados, sí
        assertTrue(PrediccionService.jornadaTerminada(jornadaCompleta(), jugados(10)));
        // Un calendario vacío también cuenta como jugado
        assertTrue(PrediccionService.jornadaTerminada(List.of(), Map.of()));
    }

    @Test
    void aMitadDeJornadaSeSigueUsandoElCsv() {
        // Sábado por la tarde: 4 jugados y 6 pendientes. Se enseña la jornada del CSV con sus resultados
        assertFalse(PrediccionService.jornadaTerminada(jornadaCompleta(), jugados(4)));
    }

    @Test
    void conDosAdelantadosPendientesLaJornadaDelCsvYaEstaTerminada() {
        // Caso real del 1/12/2026 (INC-14): 10 partidos de la jornada 14 jugados y 2 de la 23 sin jugar
        List<PartidoPendiente> calendario = jornadaCompleta();
        calendario.add(new PartidoPendiente(DIA.plusDays(3), "Sociedad", "Real Madrid"));
        calendario.add(new PartidoPendiente(DIA.plusDays(3), "Barcelona", "Ath Madrid"));

        assertTrue(PrediccionService.jornadaTerminada(calendario, jugados(10)));
    }

    @Test
    void siElCsvSoloTraePartidosSueltosSePideLaJornadaALaApi() {
        // Caso real del 2/12/2026 a las 11:42 (INC-22): el CSV ya no traía la jornada 14, solo los dos
        // adelantados de la 23, sin resultado. No son la próxima jornada
        List<PartidoPendiente> calendario = List.of(
                new PartidoPendiente(DIA.plusDays(3), "Sociedad", "Real Madrid"),
                new PartidoPendiente(DIA.plusDays(3), "Barcelona", "Ath Madrid"));

        assertTrue(PrediccionService.jornadaTerminada(calendario, Map.of()));
    }
}
