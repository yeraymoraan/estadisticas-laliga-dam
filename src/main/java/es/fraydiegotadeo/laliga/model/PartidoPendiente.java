package es.fraydiegotadeo.laliga.model;

import java.time.LocalDate;

/**
 * Partido que todavía no se ha jugado (sale del calendario de la próxima jornada).
 *
 * @param fecha     día del partido
 * @param local     equipo que juega en casa
 * @param visitante equipo que juega fuera
 * @param jornada   jornada oficial, o null si la fuente no la da (el CSV de Football-Data no la trae)
 */
public record PartidoPendiente(LocalDate fecha, String local, String visitante, Integer jornada) {

    /** Partido sin jornada conocida, como los del calendario CSV. */
    public PartidoPendiente(LocalDate fecha, String local, String visitante) {
        this(fecha, local, visitante, null);
    }
}
