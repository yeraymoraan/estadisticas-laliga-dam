package es.fraydiegotadeo.laliga.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    void traduceLosColoresDeLaApi() {
        assertEquals("rojo, blanco y azul", VistaEquipos.traducirColores("Red / White / Blue"));
        assertEquals("verde y blanco", VistaEquipos.traducirColores("Green / White"));
        // Un color que no está en la tabla se deja tal cual
        assertEquals("azul y Gold", VistaEquipos.traducirColores("Blue / Gold"));
    }
}
