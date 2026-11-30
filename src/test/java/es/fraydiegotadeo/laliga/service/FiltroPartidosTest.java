package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Comprueba los filtros de la pantalla Partidos con cuatro partidos que se pueden contar a mano. */
class FiltroPartidosTest {

    private static final LocalDate AGOSTO = LocalDate.of(2025, 8, 17);
    private static final LocalDate SEPTIEMBRE = LocalDate.of(2025, 9, 14);

    private static final List<PartidoVista> PARTIDOS = List.of(
            partido(AGOSTO, "Ath Madrid", "Betis"),
            partido(AGOSTO, "Sevilla", "Barcelona"),
            partido(SEPTIEMBRE, "Barcelona", "Ath Madrid"),
            partido(SEPTIEMBRE, "Betis", "Sevilla"));

    @Test
    void sinFiltrosDevuelveTodos() {
        assertEquals(4, FiltroPartidos.filtrar(PARTIDOS, "", FiltroPartidos.Campo.TODOS, null, null).size());
    }

    @Test
    void buscaPorNombreCompletoYSeparaCasaYFuera() {
        // "atlético" no aparece en "Ath Madrid", pero sí en su nombre completo "Atlético de Madrid"
        List<PartidoVista> todos = FiltroPartidos.filtrar(PARTIDOS, "atlético", FiltroPartidos.Campo.TODOS, null, null);
        List<PartidoVista> enCasa = FiltroPartidos.filtrar(PARTIDOS, "atlético", FiltroPartidos.Campo.EN_CASA, null, null);
        List<PartidoVista> fuera = FiltroPartidos.filtrar(PARTIDOS, "atlético", FiltroPartidos.Campo.FUERA, null, null);

        assertEquals(2, todos.size());
        assertEquals(1, enCasa.size());
        assertEquals("Betis", enCasa.get(0).visitante());
        assertEquals(1, fuera.size());
        assertEquals("Barcelona", fuera.get(0).local());
    }

    @Test
    void filtraPorFechasIncluyendoLosExtremos() {
        // Desde y hasta el mismo día: solo los dos partidos de septiembre
        List<PartidoVista> septiembre = FiltroPartidos.filtrar(PARTIDOS, "", FiltroPartidos.Campo.TODOS,
                SEPTIEMBRE, SEPTIEMBRE);
        // Solo "hasta": los de agosto
        List<PartidoVista> hastaAgosto = FiltroPartidos.filtrar(PARTIDOS, null, FiltroPartidos.Campo.TODOS,
                null, AGOSTO);

        assertEquals(2, septiembre.size());
        assertEquals(2, hastaAgosto.size());
        assertEquals(AGOSTO, hastaAgosto.get(1).fecha());
    }

    @Test
    void combinaEquipoCampoYFechas() {
        // Betis en casa a partir de septiembre: solo el Betis - Sevilla
        List<PartidoVista> resultado = FiltroPartidos.filtrar(PARTIDOS, "betis", FiltroPartidos.Campo.EN_CASA,
                SEPTIEMBRE, null);

        assertEquals(1, resultado.size());
        assertEquals("Sevilla", resultado.get(0).visitante());
    }

    /** Crea un partido de prueba solo con fecha y equipos (resultado 1-0, sin estadísticas). */
    private static PartidoVista partido(LocalDate fecha, String local, String visitante) {
        return new PartidoVista(fecha, local, visitante, 1, 0,
                null, null, null, null, null, null, null, null, null, null, null, null);
    }
}
