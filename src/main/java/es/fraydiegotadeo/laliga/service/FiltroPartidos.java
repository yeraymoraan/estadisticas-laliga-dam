package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.NombresEquipos;
import es.fraydiegotadeo.laliga.model.PartidoVista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Filtra los partidos de una temporada por equipo, por campo (en casa o fuera) y por fechas
 * (capa service). Está separado de la pantalla para poder probarlo con JUnit sin abrir la interfaz.
 */
public final class FiltroPartidos {

    /** Dónde juega el equipo buscado. toString() es el texto que se ve en el desplegable. */
    public enum Campo {
        TODOS("Casa y fuera"),
        EN_CASA("Solo en casa"),
        FUERA("Solo fuera");

        private final String texto;

        Campo(String texto) {
            this.texto = texto;
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private FiltroPartidos() {
    }

    /**
     * @param partidos partidos de la temporada
     * @param equipo   texto buscado (parte del nombre); vacío o null = cualquier equipo
     * @param campo    con un equipo escrito, si se quieren sus partidos en casa, fuera o todos;
     *                 sin equipo no se tiene en cuenta
     * @param desde    primera fecha incluida, o null para no poner límite
     * @param hasta    última fecha incluida, o null para no poner límite
     * @return los partidos que cumplen todos los filtros, en el mismo orden
     */
    public static List<PartidoVista> filtrar(List<PartidoVista> partidos, String equipo, Campo campo,
                                             LocalDate desde, LocalDate hasta) {
        String texto = equipo == null ? "" : equipo.trim().toLowerCase();
        List<PartidoVista> resultado = new ArrayList<>();

        for (PartidoVista partido : partidos) {
            if (desde != null && partido.fecha().isBefore(desde)) {
                continue;
            }
            if (hasta != null && partido.fecha().isAfter(hasta)) {
                continue;
            }
            if (texto.isEmpty() || cumpleEquipo(partido, texto, campo)) {
                resultado.add(partido);
            }
        }
        return resultado;
    }

    /** Comprueba si el equipo buscado juega el partido en el campo pedido. */
    private static boolean cumpleEquipo(PartidoVista partido, String texto, Campo campo) {
        boolean enCasa = coincide(partido.local(), texto);
        boolean fuera = coincide(partido.visitante(), texto);
        if (campo == Campo.EN_CASA) {
            return enCasa;
        }
        if (campo == Campo.FUERA) {
            return fuera;
        }
        return enCasa || fuera;
    }

    /**
     * Busca el texto en el nombre de Football-Data ("Ath Madrid") y en el completo ("Atlético de Madrid"),
     * sin distinguir mayúsculas, para que el usuario encuentre el equipo escriba como lo escriba.
     *
     * @param texto ya en minúsculas
     */
    static boolean coincide(String nombreFootballData, String texto) {
        String nombres = nombreFootballData + " " + NombresEquipos.completo(nombreFootballData);
        return nombres.toLowerCase().contains(texto);
    }
}
