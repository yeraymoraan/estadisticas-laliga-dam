package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Comprueba las estadísticas por equipo con tres partidos del Betis que se pueden calcular a mano. */
class EstadisticasEquipoServiceTest {

    private static final LocalDate DIA = LocalDate.of(2026, 8, 16);

    /**
     * Betis - Sevilla 2-0 (córners 6-2), Celta - Betis 1-1 (córners 4-3),
     * Betis - Getafe 0-1 sin córners en la fuente (N/D), Celta - Getafe 3-0 (no es del Betis).
     */
    private static final List<PartidoVista> PARTIDOS = List.of(
            partido(DIA, "Betis", "Sevilla", 2, 0, 6, 2),
            partido(DIA.plusDays(7), "Celta", "Betis", 1, 1, 4, 3),
            partido(DIA.plusDays(14), "Betis", "Getafe", 0, 1, null, null),
            partido(DIA.plusDays(14), "Celta", "Getafe", 3, 0, 5, 5));

    @Test
    void resumenConBalanceYRacha() {
        EstadisticasEquipoService.Resumen resumen = EstadisticasEquipoService.resumen(PARTIDOS, "Betis");

        assertEquals(3, resumen.jugados());
        assertEquals(2, resumen.enCasa());
        assertEquals(1, resumen.fuera());
        assertEquals(1, resumen.victorias());
        assertEquals(1, resumen.empates());
        assertEquals(1, resumen.derrotas());
        assertEquals(4, resumen.puntos());
        assertEquals(List.of("V", "E", "D"), resumen.racha());
    }

    @Test
    void mediasDeGolesEnCasaFueraYTotal() {
        EstadisticasEquipoService.Fila goles = EstadisticasEquipoService.medias(PARTIDOS, "Betis").get(0);

        // En casa: 2-0 y 0-1 → 1,00 a favor y 0,50 en contra en 2 partidos
        assertEquals("1,00", goles.casa().textoFavor());
        assertEquals("0,50", goles.casa().textoContra());
        assertEquals(2, goles.casa().partidos());
        // Fuera: 1-1
        assertEquals("1,00", goles.fuera().textoFavor());
        assertEquals("1,00", goles.fuera().textoContra());
        // Total: 3 a favor y 2 en contra en 3 partidos
        assertEquals("1,00", goles.total().textoFavor());
        assertEquals("0,67", goles.total().textoContra());
    }

    @Test
    void losPartidosSinDatoNoCuentanComoCero() {
        // El Betis - Getafe no tiene córners: en casa solo cuenta el 6-2 (1 partido), no se hace (6+0)/2
        EstadisticasEquipoService.Fila corners = EstadisticasEquipoService.medias(PARTIDOS, "Betis").get(3);

        assertEquals("Córners", corners.estadistica());
        assertEquals(1, corners.casa().partidos());
        assertEquals("6,00", corners.casa().textoFavor());
        assertEquals("2,00", corners.casa().textoContra());
        assertEquals(2, corners.total().partidos());
        // Ningún partido de la prueba tiene remates → N/D, no "0,00"
        EstadisticasEquipoService.Media remates = EstadisticasEquipoService.medias(PARTIDOS, "Betis").get(1).total();
        assertEquals("N/D", remates.textoFavor());
        assertEquals("N/D", remates.textoContra());
    }

    @Test
    void evolucionDePuntosYPartidosDelEquipo() {
        // Victoria (3), empate (4) y derrota (4); el Celta - Getafe no es del Betis
        assertEquals(List.of(3, 4, 4), EstadisticasEquipoService.evolucionPuntos(PARTIDOS, "Betis"));
        assertEquals(3, EstadisticasEquipoService.partidosDe(PARTIDOS, "Betis").size());
        assertEquals("E", EstadisticasEquipoService.signo(PARTIDOS.get(1), "Betis"));
        assertEquals("E", EstadisticasEquipoService.signo(PARTIDOS.get(1), "Celta"));
        assertEquals("D", EstadisticasEquipoService.signo(PARTIDOS.get(2), "Betis"));
    }

    @Test
    void equiposOrdenadosPorNombreCompleto() {
        // "Betis" se muestra como "Real Betis", así que va después de "Getafe"
        assertEquals(List.of("Celta", "Getafe", "Betis", "Sevilla"), EstadisticasEquipoService.equipos(PARTIDOS));
    }

    /** Partido de prueba con goles y córners; el resto de estadísticas a null. */
    private static PartidoVista partido(LocalDate fecha, String local, String visitante, int golesLocal,
                                        int golesVisitante, Integer cornersLocal, Integer cornersVisitante) {
        return new PartidoVista(fecha, local, visitante, golesLocal, golesVisitante,
                null, null, null, null, cornersLocal, cornersVisitante, null, null, null, null, null, null);
    }
}
