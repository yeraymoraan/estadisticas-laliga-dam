package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.model.FichaClub;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Textos de la ficha de equipo que no necesitan abrir la ventana. */
class FichaEquipoTest {

    @Test
    void inicialesParaLosEquiposSinEscudo() {
        assertEquals("RS", Escudos.iniciales("Real Sociedad"));
        // Una sola palabra: sus dos primeras letras
        assertEquals("AL", Escudos.iniciales("Albacete"));
        // "de" se salta porque es corta y en minúscula
        assertEquals("DL", Escudos.iniciales("Deportivo de La Coruña"));
    }

    @Test
    void sinFichaDelClubSoloAvisaSiElEscudoEsDelHeredero() {
        // INC-28: sin ficha no se escribe nada, salvo que el escudo sea el de otro club
        String zaragoza = VistaEquipos.textoClub("Zaragoza", null);
        String logrones = VistaEquipos.textoClub("Logrones", null);

        assertEquals("", zaragoza);
        assertTrue(logrones.contains("desapareció"));
    }

    @Test
    void elEstadioSeDiceQueEsElActual() {
        // INC-16: en 1995/96 el Atlético jugaba en el Calderón, no en el estadio que da hoy la API
        FichaClub atletico = new FichaClub("Ath Madrid", "https://crests.football-data.org/78.png", 1903,
                "Estadio Metropolitano", "Red / White / Blue");

        assertEquals("Fundado en 1903 · Estadio actual: Estadio Metropolitano · Colores: rojo, blanco y azul",
                VistaEquipos.textoClub("Ath Madrid", atletico));
    }

    @Test
    void sinPartidosDiceQueJugoEnUnaDivisionInferior() {
        // El Alavés existía en 1995/96 pero estaba en Segunda B
        assertTrue(VistaEquipos.textoSinPartidos("Alaves").startsWith("Esta temporada jugó en una división inferior"));
        // El Logroñés desapareció: en algunas temporadas ya no jugaba en ninguna división
        String logrones = VistaEquipos.textoSinPartidos("Logrones");
        assertTrue(logrones.contains("o el club ya había desaparecido"));
        assertFalse(logrones.startsWith("Esta temporada jugó"));
    }

    @Test
    void traduceLosColoresDeLaApi() {
        assertEquals("rojo, blanco y azul", VistaEquipos.traducirColores("Red / White / Blue"));
        assertEquals("verde y blanco", VistaEquipos.traducirColores("Green / White"));
        // Un color que no está en la tabla se deja tal cual
        assertEquals("azul y Gold", VistaEquipos.traducirColores("Blue / Gold"));
    }
}
