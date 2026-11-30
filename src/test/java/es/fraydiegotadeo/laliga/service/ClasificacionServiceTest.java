package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Comprueba el cálculo de la clasificación con un ejemplo que se puede hacer a mano. */
class ClasificacionServiceTest {

    @Test
    void calculaPuntosYBalance() {
        // A gana 2-1 en casa (3 puntos) y empata 0-0 fuera (1 punto) → A: 4 puntos, DG +1; B: 1 punto
        LocalDate dia = LocalDate.of(2025, 8, 16);
        List<PartidoVista> partidos = List.of(
                partido(dia, "A", "B", 2, 1),
                partido(dia.plusDays(1), "B", "A", 0, 0));

        List<ClasificacionService.Fila> tabla = new ClasificacionService().calcular(partidos);

        assertEquals("A", tabla.get(0).equipo());
        assertEquals(4, tabla.get(0).puntos());
        assertEquals(1, tabla.get(0).diferencia());
        assertEquals(1, tabla.get(1).puntos());
    }

    @Test
    void desempataPorEnfrentamientosDirectos() {
        // A y B acaban con 4 puntos. B tiene mejor diferencia de goles en total (+4 frente a +1),
        // pero A le ganó 1-0 y empataron 0-0: en los partidos entre ellos A suma 4 puntos y B solo 1.
        LocalDate dia = LocalDate.of(2025, 8, 16);
        List<PartidoVista> partidos = List.of(
                partido(dia, "A", "B", 1, 0),
                partido(dia.plusDays(7), "B", "A", 0, 0),
                partido(dia.plusDays(14), "B", "C", 5, 0));

        List<ClasificacionService.Fila> tabla = new ClasificacionService().calcular(partidos);

        assertEquals(4, tabla.get(0).puntos());
        assertEquals(4, tabla.get(1).puntos());
        assertEquals("A", tabla.get(0).equipo());
        assertEquals("B", tabla.get(1).equipo());
    }

    @Test
    void sinIdaYVueltaDesempataPorDiferenciaDeGoles() {
        // Igual que el anterior pero sin el B-A: falta un partido entre ellos, así que los
        // enfrentamientos directos aún no cuentan y gana B por diferencia de goles (+4 frente a +1)
        LocalDate dia = LocalDate.of(2025, 8, 16);
        List<PartidoVista> partidos = List.of(
                partido(dia, "A", "B", 1, 0),
                partido(dia.plusDays(14), "B", "C", 5, 0));

        List<ClasificacionService.Fila> tabla = new ClasificacionService().calcular(partidos);

        assertEquals(3, tabla.get(0).puntos());
        assertEquals(3, tabla.get(1).puntos());
        assertEquals("B", tabla.get(0).equipo());
        assertEquals("A", tabla.get(1).equipo());
    }

    @Test
    void antesDe1995LaVictoriaValiaDosPuntos() {
        // Último partido de 1994/95 y primero de 1995/96
        assertEquals(2, ClasificacionService.puntosVictoria(LocalDate.of(1995, 6, 18)));
        assertEquals(3, ClasificacionService.puntosVictoria(LocalDate.of(1995, 9, 2)));

        // Una victoria y un empate en 1993/94: 2 + 1 = 3 puntos (con la regla actual serían 4)
        LocalDate dia = LocalDate.of(1993, 9, 5);
        List<PartidoVista> partidos = List.of(
                partido(dia, "A", "B", 2, 0),
                partido(dia.plusDays(7), "B", "A", 1, 1));

        assertEquals(3, new ClasificacionService().calcular(partidos).get(0).puntos());
    }

    @Test
    void zonasDeLaClasificacion() {
        assertEquals(ClasificacionService.Zona.CHAMPIONS, ClasificacionService.zona(4, 20));
        assertEquals(ClasificacionService.Zona.EUROPA_LEAGUE, ClasificacionService.zona(5, 20));
        assertEquals(ClasificacionService.Zona.CONFERENCE_LEAGUE, ClasificacionService.zona(6, 20));
        assertEquals(ClasificacionService.Zona.NINGUNA, ClasificacionService.zona(17, 20));
        assertEquals(ClasificacionService.Zona.DESCENSO, ClasificacionService.zona(18, 20));
        // Con 22 equipos (1995/96) el 18 se salva y desciende del 20 al 22
        assertEquals(ClasificacionService.Zona.NINGUNA, ClasificacionService.zona(18, 22));
        assertEquals(ClasificacionService.Zona.DESCENSO, ClasificacionService.zona(20, 22));
    }

    /** Crea un partido de prueba solo con el resultado (el resto de estadísticas a null). */
    private static PartidoVista partido(LocalDate fecha, String local, String visitante,
                                        int golesLocal, int golesVisitante) {
        return new PartidoVista(fecha, local, visitante, golesLocal, golesVisitante,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
