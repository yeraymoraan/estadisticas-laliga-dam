package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JornadasServiceTest {

    private static final LocalDate DIA = LocalDate.of(2026, 8, 15);

    @Test
    void reparteLosPartidosEnJornadas() {
        // Liga de 4 equipos: dos partidos por jornada
        List<PartidoVista> partidos = List.of(
                partido(0, "A", "B"), partido(0, "C", "D"),     // jornada 1
                partido(7, "A", "C"), partido(8, "B", "D"),     // jornada 2
                partido(14, "D", "A"), partido(14, "B", "C"));  // jornada 3

        List<JornadasService.Jornada> jornadas = JornadasService.agrupar(partidos);

        assertEquals(3, jornadas.size());
        assertEquals(2, jornadas.get(0).partidos().size());
        assertEquals("A", jornadas.get(1).partidos().get(0).local());
        assertEquals(3, jornadas.get(2).numero());
    }

    @Test
    void unAplazadoQuedaEnLaJornadaEnQueSeJuega() {
        // C - D (jornada 1) se aplaza y se juega después de la jornada 2
        List<PartidoVista> partidos = List.of(
                partido(0, "A", "B"),
                partido(7, "A", "C"), partido(7, "B", "D"),
                partido(10, "C", "D"));

        List<JornadasService.Jornada> jornadas = JornadasService.agrupar(partidos);

        assertEquals(1, jornadas.get(0).partidos().size());
        assertEquals(3, jornadas.get(1).partidos().size()); // El aplazado cae en la jornada 2
    }

    @Test
    void conLaJornadaOficialElAplazadoVuelveASuJornada() {
        // El mismo caso, pero sabiendo por la API que C - D es de la jornada 1
        List<PartidoVista> partidos = List.of(
                partido(0, "A", "B"),
                partido(7, "A", "C"), partido(7, "B", "D"),
                partido(10, "C", "D"));

        List<JornadasService.Jornada> jornadas = JornadasService.agrupar(partidos, Map.of("C|D", 1));

        assertEquals(2, jornadas.get(0).partidos().size()); // A - B y el aplazado C - D
        assertEquals(2, jornadas.get(1).partidos().size());
    }

    @Test
    void unAdelantadoNoDescolocaLasJornadasSiguientes() {
        // Caso del 2/12/2026: A - B es de la jornada 3 pero se juega antes de la 2.
        // Contando partidos saldría en la 2 y empujaría el A - C de la jornada 2 a la 3.
        List<PartidoVista> partidos = List.of(
                partido(0, "A", "D"), partido(0, "B", "C"),   // jornada 1
                partido(3, "A", "B"),                         // jornada 3, adelantado
                partido(7, "A", "C"), partido(7, "B", "D"));  // jornada 2
        Map<String, Integer> oficiales = Map.of("A|D", 1, "B|C", 1, "A|B", 3, "A|C", 2, "B|D", 2);

        List<JornadasService.Jornada> jornadas = JornadasService.agrupar(partidos, oficiales);

        assertEquals(3, jornadas.size());
        assertEquals(2, jornadas.get(1).partidos().size()); // A - C y B - D en la 2
        assertEquals("A", jornadas.get(2).partidos().get(0).local()); // A - B en la 3
        assertEquals(3, jornadas.get(2).numero());
    }

    private static PartidoVista partido(int dias, String local, String visitante) {
        return new PartidoVista(DIA.plusDays(dias), local, visitante, 1, 0,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
