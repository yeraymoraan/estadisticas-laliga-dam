package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.model.NombresEquipos;
import es.fraydiegotadeo.laliga.model.PartidoVista;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Estadísticas de un equipo en una temporada: balance de resultados, racha y medias por partido
 * (goles, remates, córners, tarjetas y faltas) en casa, fuera y en total (capa service).
 *
 * Cada media indica con cuántos partidos se ha calculado. Si la fuente no tiene un dato en un partido
 * (por ejemplo, los córners de los años 90), ese partido no cuenta para esa media; nunca se toma como 0.
 */
public final class EstadisticasEquipoService {

    private static final Locale ESPANIA = Locale.forLanguageTag("es-ES");

    /** Cuántos partidos se enseñan en la racha. */
    private static final int PARTIDOS_RACHA = 5;

    /**
     * Media por partido de lo que hace el equipo (a favor) y de lo que le hacen (en contra).
     *
     * @param partidos partidos que tienen este dato; si es 0 la media no existe y se muestra N/D
     */
    public record Media(double favor, double contra, int partidos) {

        /** @return la media a favor con dos decimales ("1,43"), o "N/D" si no hay ningún partido con el dato */
        public String textoFavor() {
            return conDosDecimales(favor);
        }

        /** @return la media en contra con dos decimales ("0,86"), o "N/D" si no hay ningún partido con el dato */
        public String textoContra() {
            return conDosDecimales(contra);
        }

        private String conDosDecimales(double valor) {
            if (partidos == 0) {
                return PartidoVista.NO_DISPONIBLE;
            }
            return String.format(ESPANIA, "%.2f", valor);
        }
    }

    /** Una fila de la tabla: una estadística en casa, fuera y en total. */
    public record Fila(String estadistica, Media casa, Media fuera, Media total) {
    }

    /**
     * Balance de la temporada.
     *
     * @param puntos con 2 o 3 puntos por victoria según la temporada, igual que la clasificación
     * @param racha  resultados de los últimos partidos, del más antiguo al más reciente ("V", "E" o "D")
     */
    public record Resumen(int jugados, int enCasa, int fuera, int victorias, int empates, int derrotas,
                          int puntos, List<String> racha) {
    }

    private EstadisticasEquipoService() {
    }

    /**
     * @return los equipos que han jugado en la temporada, ordenados por su nombre completo
     */
    public static List<String> equipos(List<PartidoVista> partidos) {
        List<String> equipos = new ArrayList<>();
        for (PartidoVista partido : partidos) {
            if (!equipos.contains(partido.local())) {
                equipos.add(partido.local());
            }
            if (!equipos.contains(partido.visitante())) {
                equipos.add(partido.visitante());
            }
        }
        // Se ordena por el nombre que ve el usuario ("Atlético de Madrid"), no por el de Football-Data
        equipos.sort(Comparator.comparing(NombresEquipos::completo));
        return equipos;
    }

    /** Victorias, empates, derrotas y racha del equipo en esos partidos. */
    public static Resumen resumen(List<PartidoVista> partidos, String equipo) {
        List<PartidoVista> suyos = new ArrayList<>();
        int enCasa = 0;
        int victorias = 0;
        int empates = 0;
        int puntos = 0;
        for (PartidoVista partido : partidos) {
            boolean esLocal = partido.local().equals(equipo);
            if (!esLocal && !partido.visitante().equals(equipo)) {
                continue;
            }
            suyos.add(partido);
            if (esLocal) {
                enCasa++;
            }
            String signo = signo(partido, esLocal);
            if (signo.equals("V")) {
                victorias++;
                puntos += ClasificacionService.puntosVictoria(partido.fecha());
            } else if (signo.equals("E")) {
                empates++;
                puntos++;
            }
        }
        int derrotas = suyos.size() - victorias - empates;

        // Racha: los últimos partidos por fecha
        suyos.sort(Comparator.comparing(PartidoVista::fecha));
        List<String> racha = new ArrayList<>();
        int desde = Math.max(0, suyos.size() - PARTIDOS_RACHA);
        for (int i = desde; i < suyos.size(); i++) {
            PartidoVista partido = suyos.get(i);
            racha.add(signo(partido, partido.local().equals(equipo)));
        }
        return new Resumen(suyos.size(), enCasa, suyos.size() - enCasa, victorias, empates, derrotas, puntos, racha);
    }

    /** @return los partidos en los que juega el equipo, ordenados por fecha */
    public static List<PartidoVista> partidosDe(List<PartidoVista> partidos, String equipo) {
        List<PartidoVista> suyos = new ArrayList<>();
        for (PartidoVista partido : partidos) {
            if (partido.local().equals(equipo) || partido.visitante().equals(equipo)) {
                suyos.add(partido);
            }
        }
        suyos.sort(Comparator.comparing(PartidoVista::fecha));
        return suyos;
    }

    /**
     * Puntos acumulados después de cada partido, para el gráfico de la ficha del equipo.
     * Ejemplo: victoria, empate, derrota (con 3 puntos por victoria) → [3, 4, 4].
     */
    public static List<Integer> evolucionPuntos(List<PartidoVista> partidos, String equipo) {
        List<Integer> evolucion = new ArrayList<>();
        int puntos = 0;
        for (PartidoVista partido : partidosDe(partidos, equipo)) {
            String resultado = signo(partido, equipo);
            if (resultado.equals("V")) {
                puntos += ClasificacionService.puntosVictoria(partido.fecha());
            } else if (resultado.equals("E")) {
                puntos++;
            }
            evolucion.add(puntos);
        }
        return evolucion;
    }

    /** @return "V", "E" o "D" desde el punto de vista del equipo (que debe jugar el partido) */
    public static String signo(PartidoVista partido, String equipo) {
        return signo(partido, partido.local().equals(equipo));
    }

    /** Tabla de medias del equipo: una fila por estadística. */
    public static List<Fila> medias(List<PartidoVista> partidos, String equipo) {
        List<Fila> filas = new ArrayList<>();
        // PartidoVista::golesLocal es una referencia a método: le dice a fila() qué dato leer de cada partido
        filas.add(fila("Goles", partidos, equipo, PartidoVista::golesLocal, PartidoVista::golesVisitante));
        filas.add(fila("Remates", partidos, equipo, PartidoVista::rematesLocal, PartidoVista::rematesVisitante));
        filas.add(fila("Remates a puerta", partidos, equipo,
                PartidoVista::rematesPuertaLocal, PartidoVista::rematesPuertaVisitante));
        filas.add(fila("Córners", partidos, equipo, PartidoVista::cornersLocal, PartidoVista::cornersVisitante));
        filas.add(fila("Amarillas", partidos, equipo, PartidoVista::amarillasLocal, PartidoVista::amarillasVisitante));
        filas.add(fila("Rojas", partidos, equipo, PartidoVista::rojasLocal, PartidoVista::rojasVisitante));
        filas.add(fila("Faltas", partidos, equipo, PartidoVista::faltasLocal, PartidoVista::faltasVisitante));
        return filas;
    }

    /**
     * Calcula una estadística en casa, fuera y en total.
     * Las funciones datoLocal y datoVisitante funcionan igual que en MediasEquipos.
     */
    static Fila fila(String nombre, List<PartidoVista> partidos, String equipo,
                     Function<PartidoVista, Integer> datoLocal, Function<PartidoVista, Integer> datoVisitante) {
        // Posición 0 = en casa, 1 = fuera. Se suman por separado y el total es la suma de los dos.
        double[] favor = new double[2];
        double[] contra = new double[2];
        int[] cuantos = new int[2];

        for (PartidoVista partido : partidos) {
            Integer local = datoLocal.apply(partido);
            Integer visitante = datoVisitante.apply(partido);
            // Sin el dato de los dos equipos el partido no cuenta (N/D no es 0)
            if (local == null || visitante == null) {
                continue;
            }
            if (partido.local().equals(equipo)) {
                favor[0] += local;
                contra[0] += visitante;
                cuantos[0]++;
            } else if (partido.visitante().equals(equipo)) {
                favor[1] += visitante;
                contra[1] += local;
                cuantos[1]++;
            }
        }

        Media casa = media(favor[0], contra[0], cuantos[0]);
        Media fuera = media(favor[1], contra[1], cuantos[1]);
        Media total = media(favor[0] + favor[1], contra[0] + contra[1], cuantos[0] + cuantos[1]);
        return new Fila(nombre, casa, fuera, total);
    }

    /** Divide las sumas entre el número de partidos, sin dividir entre 0. */
    private static Media media(double favor, double contra, int partidos) {
        if (partidos == 0) {
            return new Media(0, 0, 0);
        }
        return new Media(favor / partidos, contra / partidos, partidos);
    }

    /** "V", "E" o "D" desde el punto de vista del equipo. */
    private static String signo(PartidoVista partido, boolean esLocal) {
        int marcados = esLocal ? partido.golesLocal() : partido.golesVisitante();
        int recibidos = esLocal ? partido.golesVisitante() : partido.golesLocal();
        if (marcados > recibidos) {
            return "V";
        }
        if (marcados == recibidos) {
            return "E";
        }
        return "D";
    }
}
