package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.PartidoVista;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula la clasificación de una temporada a partir de sus partidos (capa service).
 *
 * Victoria = 3 puntos (2 hasta la temporada 1994/95), empate = 1, derrota = 0.
 * Orden (artículo 201 del Reglamento General de la RFEF): puntos y, si hay empate a puntos,
 * 1. puntos en los partidos jugados entre los equipos empatados,
 * 2. diferencia de goles en esos partidos,
 * 3. diferencia de goles en toda la liga,
 * 4. goles a favor en toda la liga,
 * 5. nombre del equipo (solo para que el orden sea siempre el mismo).
 *
 * LIMITACIONES: no se aplica el juego limpio (fair play) ni el partido de desempate, y los
 * enfrentamientos directos solo se usan cuando ya se han jugado todos los partidos entre los
 * equipos empatados (a mitad de temporada se pasa directamente al criterio 3).
 */
public final class ClasificacionService {

    private static final int PUNTOS_EMPATE = 1;

    /**
     * LaLiga da 3 puntos por victoria desde la temporada 1995/96; antes daba 2 (INC-11).
     * Todos los partidos de 1995/96 son de después del 1 de julio de 1995 y los de 1994/95 de antes.
     */
    private static final LocalDate INICIO_TRES_PUNTOS = LocalDate.of(1995, 7, 1);

    /**
     * @param fecha día del partido
     * @return los puntos que valía una victoria ese día: 2 antes de 1995/96 y 3 después
     */
    public static int puntosVictoria(LocalDate fecha) {
        if (fecha.isBefore(INICIO_TRES_PUNTOS)) {
            return 2;
        }
        return 3;
    }

    /**
     * Zona de la clasificación según el puesto. Es un enum: un tipo con un número fijo de valores.
     * Reparto habitual de LaLiga: 1-4 Champions, 5 Europa League, 6 Conference League y los 3
     * últimos descienden. Puede variar un poco cada año según quién gane la Copa del Rey.
     * Solo vale para la temporada en curso: en las pasadas el reparto era otro, así que la pantalla
     * Clasificación no colorea las zonas de esas temporadas (INC-15).
     */
    public enum Zona {
        CHAMPIONS, EUROPA_LEAGUE, CONFERENCE_LEAGUE, NINGUNA, DESCENSO
    }

    /**
     * @param posicion puesto en la clasificación, empezando en 1
     * @param equipos  número de equipos de la liga (20 ahora; 22 en 1995/96 y 1996/97)
     * @return la zona de ese puesto
     */
    public static Zona zona(int posicion, int equipos) {
        if (posicion <= 4) {
            return Zona.CHAMPIONS;
        }
        if (posicion == 5) {
            return Zona.EUROPA_LEAGUE;
        }
        if (posicion == 6) {
            return Zona.CONFERENCE_LEAGUE;
        }
        if (posicion > equipos - 3) {
            return Zona.DESCENSO;
        }
        return Zona.NINGUNA;
    }

    /** Una fila de la tabla de clasificación. */
    public record Fila(String equipo, int jugados, int victorias, int empates,
                       int derrotas, int golesFavor, int golesContra, int puntos) {

        /** @return diferencia de goles: a favor menos en contra */
        public int diferencia() {
            return golesFavor - golesContra;
        }
    }

    /**
     * Clase auxiliar que va sumando los datos de un equipo mientras se recorren los partidos.
     * A diferencia del record Fila, sus campos sí se pueden modificar.
     */
    private static final class Acumulado {
        private final String equipo;
        private int jugados;
        private int victorias;
        private int empates;
        private int derrotas;
        private int golesFavor;
        private int golesContra;
        private int puntos;

        Acumulado(String equipo) {
            this.equipo = equipo;
        }

        /**
         * Suma un partido desde el punto de vista de este equipo.
         *
         * @param puntosVictoria 2 o 3, según la temporada (ver ClasificacionService.puntosVictoria)
         */
        void sumarPartido(int golesMarcados, int golesRecibidos, int puntosVictoria) {
            jugados++;
            golesFavor += golesMarcados;
            golesContra += golesRecibidos;

            if (golesMarcados > golesRecibidos) {
                victorias++;
                puntos += puntosVictoria;
            } else if (golesMarcados == golesRecibidos) {
                empates++;
                puntos += PUNTOS_EMPATE;
            } else {
                derrotas++;
            }
        }

        Fila aFila() {
            return new Fila(equipo, jugados, victorias, empates, derrotas, golesFavor, golesContra, puntos);
        }
    }

    /**
     * @param partidos partidos terminados de una temporada
     * @return clasificación ordenada del primero al último
     */
    public List<Fila> calcular(List<PartidoVista> partidos) {
        List<Fila> porPuntos = sumarPartidos(partidos);

        // Primero se ordena solo por puntos (y por nombre, para que los empatados queden juntos
        // siempre en el mismo orden). Después se desempata cada grupo de equipos con los mismos puntos.
        // Fila::puntos es una referencia a método: equivale a la lambda fila -> fila.puntos()
        porPuntos.sort(Comparator.comparingInt(Fila::puntos).reversed()
                .thenComparing(Fila::equipo));

        List<Fila> clasificacion = new ArrayList<>();
        int inicio = 0;
        while (inicio < porPuntos.size()) {
            // Se busca dónde acaba el grupo de equipos con los mismos puntos que el de la posición "inicio"
            int fin = inicio + 1;
            while (fin < porPuntos.size() && porPuntos.get(fin).puntos() == porPuntos.get(inicio).puntos()) {
                fin++;
            }
            List<Fila> empatados = new ArrayList<>(porPuntos.subList(inicio, fin));
            if (empatados.size() > 1) {
                desempatar(empatados, partidos);
            }
            clasificacion.addAll(empatados);
            inicio = fin;
        }
        return clasificacion;
    }

    /**
     * Ordena un grupo de equipos empatados a puntos con los criterios de desempate de LaLiga.
     *
     * Con dos equipos el reglamento mira la diferencia de goles de sus dos partidos; con tres o más,
     * primero los puntos entre ellos. Para dos equipos los dos criterios dan el mismo resultado
     * (quien saca más puntos en la ida y la vuelta siempre tiene mejor diferencia de goles), así que
     * se usa el mismo método para cualquier número de equipos.
     *
     * @param empatados equipos con los mismos puntos; la lista se ordena dentro del método
     * @param partidos  todos los partidos de la temporada
     */
    private void desempatar(List<Fila> empatados, List<PartidoVista> partidos) {
        List<String> nombres = new ArrayList<>();
        for (Fila fila : empatados) {
            nombres.add(fila.equipo());
        }

        List<PartidoVista> entreEllos = new ArrayList<>();
        for (PartidoVista partido : partidos) {
            if (nombres.contains(partido.local()) && nombres.contains(partido.visitante())) {
                entreEllos.add(partido);
            }
        }

        Comparator<Fila> general = Comparator.comparingInt(Fila::diferencia).reversed()
                .thenComparing(Comparator.comparingInt(Fila::golesFavor).reversed())
                .thenComparing(Fila::equipo);

        // Cada pareja juega dos veces (ida y vuelta): con n equipos son n * (n - 1) partidos.
        // Si falta alguno, los enfrentamientos directos todavía no sirven para desempatar.
        int partidosNecesarios = empatados.size() * (empatados.size() - 1);
        if (entreEllos.size() < partidosNecesarios) {
            empatados.sort(general);
            return;
        }

        // "Mini liga" solo con los partidos entre los empatados, como si los demás equipos no existieran
        Map<String, Fila> particular = new HashMap<>();
        for (Fila fila : sumarPartidos(entreEllos)) {
            particular.put(fila.equipo(), fila);
        }

        Comparator<Fila> directo = Comparator.comparingInt((Fila fila) -> particular.get(fila.equipo()).puntos()).reversed()
                .thenComparing(Comparator.comparingInt((Fila fila) -> particular.get(fila.equipo()).diferencia()).reversed());
        empatados.sort(directo.thenComparing(general));
    }

    /**
     * Suma los partidos y devuelve una fila por equipo, sin ordenar.
     * Se usa para la liga completa y para la "mini liga" de los equipos empatados.
     */
    private static List<Fila> sumarPartidos(List<PartidoVista> partidos) {
        // Mapa nombre del equipo → datos acumulados, para encontrar cada equipo rápidamente
        Map<String, Acumulado> equipos = new HashMap<>();

        for (PartidoVista partido : partidos) {
            int victoria = puntosVictoria(partido.fecha());
            // Cada partido cuenta para los dos equipos, con los goles "al revés" para el visitante
            obtenerAcumulado(equipos, partido.local())
                    .sumarPartido(partido.golesLocal(), partido.golesVisitante(), victoria);
            obtenerAcumulado(equipos, partido.visitante())
                    .sumarPartido(partido.golesVisitante(), partido.golesLocal(), victoria);
        }

        List<Fila> filas = new ArrayList<>();
        for (Acumulado acumulado : equipos.values()) {
            filas.add(acumulado.aFila());
        }
        return filas;
    }

    /** Devuelve el acumulado del equipo, creándolo si es la primera vez que aparece. */
    private static Acumulado obtenerAcumulado(Map<String, Acumulado> equipos, String nombre) {
        Acumulado acumulado = equipos.get(nombre);
        if (acumulado == null) {
            acumulado = new Acumulado(nombre);
            equipos.put(nombre, acumulado);
        }
        return acumulado;
    }
}
