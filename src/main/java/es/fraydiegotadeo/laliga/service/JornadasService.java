package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reparte los partidos de una temporada en jornadas.
 *
 * Si se conoce la jornada oficial de un partido (la guarda ActualizacionService con la API de
 * football-data.org) se usa esa. Si no, se calcula, porque los CSV de Football-Data no la dicen: se
 * recorren los partidos por fecha y se cuenta cuántos lleva jugados cada equipo. Un partido es de la
 * jornada siguiente a la del equipo que más partidos lleva de los dos.
 * Ejemplo: si el local lleva 12 partidos y el visitante 12, el partido es de la jornada 13.
 *
 * LIMITACIÓN del cálculo: un partido aplazado o adelantado queda en la jornada en la que se jugó.
 * Con la jornada oficial no pasa (se guarda desde la 2023/24, lo que da el plan gratuito de la API).
 */
public final class JornadasService {

    /** Una jornada con su número y sus partidos. */
    public record Jornada(int numero, List<PartidoVista> partidos) {
    }

    private JornadasService() {
    }

    /**
     * @param partidos partidos de una temporada ordenados por fecha (como los devuelve el repositorio)
     * @return las jornadas calculadas contando partidos, de la 1 a la última
     */
    public static List<Jornada> agrupar(List<PartidoVista> partidos) {
        return agrupar(partidos, Map.of());
    }

    /**
     * @param partidos  partidos de una temporada ordenados por fecha
     * @param oficiales mapa "local|visitante" → jornada oficial (puede estar vacío)
     * @return las jornadas, de la 1 a la última
     */
    public static List<Jornada> agrupar(List<PartidoVista> partidos, Map<String, Integer> oficiales) {
        Map<String, Integer> jugadosPorEquipo = new HashMap<>();
        // Mapa número de jornada → partidos de esa jornada
        Map<Integer, List<PartidoVista>> porJornada = new HashMap<>();
        int ultimaJornada = 0;

        for (PartidoVista partido : partidos) {
            int jugadosLocal = jugadosPorEquipo.getOrDefault(partido.local(), 0);
            int jugadosVisitante = jugadosPorEquipo.getOrDefault(partido.visitante(), 0);
            Integer oficial = oficiales.get(partido.local() + "|" + partido.visitante());
            int numero;
            if (oficial != null) {
                numero = oficial;
            } else {
                numero = Math.max(jugadosLocal, jugadosVisitante) + 1;
            }

            List<PartidoVista> lista = porJornada.get(numero);
            if (lista == null) {
                lista = new ArrayList<>();
                porJornada.put(numero, lista);
            }
            lista.add(partido);

            jugadosPorEquipo.put(partido.local(), jugadosLocal + 1);
            jugadosPorEquipo.put(partido.visitante(), jugadosVisitante + 1);
            ultimaJornada = Math.max(ultimaJornada, numero);
        }

        List<Jornada> jornadas = new ArrayList<>();
        for (int numero = 1; numero <= ultimaJornada; numero++) {
            List<PartidoVista> lista = porJornada.get(numero);
            if (lista != null) {
                jornadas.add(new Jornada(numero, lista));
            }
        }
        return jornadas;
    }
}
