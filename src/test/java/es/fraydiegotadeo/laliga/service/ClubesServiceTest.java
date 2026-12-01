package es.fraydiegotadeo.laliga.service;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** De dónde sale el escudo de cada equipo (no descarga nada). */
class ClubesServiceTest {

    @Test
    void losEquiposQueBajaronAntesDe2023TienenEscudoEnTheSportsDb() {
        // Los 19 equipos del histórico (1993/94 - 2026/27) que no aparecen en football-data.org desde la 2023/24
        List<String> antiguos = List.of("Albacete", "Compostela", "Cordoba", "Eibar", "Extremadura", "Gimnastic",
                "Hercules", "Huesca", "Lerida", "Logrones", "Merida", "Murcia", "Numancia", "Recreativo",
                "Salamanca", "Sp Gijon", "Tenerife", "Xerez", "Zaragoza");
        for (String equipo : antiguos) {
            assertTrue(ClubesService.escudoDeTheSportsDb(equipo), equipo);
        }
        // Los actuales salen de football-data.org
        assertFalse(ClubesService.escudoDeTheSportsDb("Barcelona"));
    }

    @Test
    void avisaDeLosClubesDesaparecidos() {
        // CD Logroñés desapareció en 2009; el escudo que hay es el de la SD Logroñés
        assertTrue(ClubesService.escudoDeHeredero("Logrones"));
        assertFalse(ClubesService.escudoDeHeredero("Zaragoza"));
    }
}
