package es.fraydiegotadeo.laliga.importer;

import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import org.junit.jupiter.api.Test;

import java.io.StringReader;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Pruebas del lector del calendario (fixtures.csv). */
class CsvCalendarioParserTest {

    @Test
    void soloLeeLosPartidosDePrimeraDivision() throws Exception {
        // E0 es la Premier League inglesa: se tiene que ignorar
        String csv = """
                Div,Date,Time,HomeTeam,AwayTeam,AvgH
                E0,21/11/2026,13:30,Arsenal,Chelsea,2.1
                SP1,22/11/2026,20:00,Barcelona,Villarreal,1.4
                """;

        List<PartidoPendiente> partidos = new CsvCalendarioParser().leer(new StringReader(csv));

        assertEquals(1, partidos.size());
        assertEquals("Barcelona", partidos.get(0).local());
        assertEquals(LocalDate.of(2026, 11, 22), partidos.get(0).fecha());
    }

    @Test
    void devuelveLosPartidosOrdenadosPorFecha() throws Exception {
        // Orden del fixtures.csv real del 1/12/2026: primero los adelantados del 2/12 (INC-14)
        String csv = """
                Div,Date,Time,HomeTeam,AwayTeam
                SP1,02/12/2026,18:00,Sociedad,Real Madrid
                SP1,27/11/2026,20:00,Levante,Santander
                SP1,30/11/2026,20:00,Espanol,Getafe
                """;

        List<PartidoPendiente> partidos = new CsvCalendarioParser().leer(new StringReader(csv));

        assertEquals(LocalDate.of(2026, 11, 27), partidos.get(0).fecha());
        assertEquals(LocalDate.of(2026, 11, 30), partidos.get(1).fecha());
        assertEquals(LocalDate.of(2026, 12, 2), partidos.get(2).fecha());
    }
}
