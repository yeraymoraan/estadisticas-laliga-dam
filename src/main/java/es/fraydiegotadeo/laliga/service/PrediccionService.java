package es.fraydiegotadeo.laliga.service;

import es.fraydiegotadeo.laliga.importer.ClienteApiCalendario;
import es.fraydiegotadeo.laliga.importer.ClienteFootballData;
import es.fraydiegotadeo.laliga.importer.CsvCalendarioParser;
import es.fraydiegotadeo.laliga.model.PartidoPendiente;
import es.fraydiegotadeo.laliga.model.PartidoVista;
import es.fraydiegotadeo.laliga.repository.ConexionMySql;
import es.fraydiegotadeo.laliga.repository.PartidosRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Prepara la predicción de la próxima jornada: descarga el calendario, carga de MySQL los partidos
 * de la temporada actual y la anterior y predice cada partido con el modelo de Poisson.
 *
 * El calendario sale de fixtures.csv (football-data.co.uk). Cuando todos sus partidos ya se han jugado
 * y hay una clave de football-data.org configurada, se pide la jornada siguiente a su API REST (INC-10).
 *
 * Antes este código estaba en App.java; se ha pasado a la capa service para que la interfaz
 * solo se encargue de mostrar los datos.
 */
public final class PrediccionService {

    /** Archivo donde se guarda el último calendario descargado. */
    private static final Path ARCHIVO_CALENDARIO = Path.of("data", "fixtures.csv");

    /** Con 20 equipos cada jornada tiene 10 partidos. */
    private static final int PARTIDOS_POR_JORNADA = 10;

    /**
     * Un partido del calendario con su predicción y, si ya se ha jugado, su resultado real.
     *
     * Football-Data tarda unos días en cambiar el calendario a la jornada siguiente, así que a veces
     * el calendario trae partidos que ya tienen resultado. La predicción se sigue haciendo solo con
     * los partidos anteriores a su fecha, así que es justo compararla con lo que pasó.
     *
     * @param resultadoReal el partido ya jugado, o null si todavía no se ha jugado
     * @param jornada       jornada oficial del partido, o null si el calendario no la da (CSV)
     */
    public record PartidoPredicho(Prediccion prediccion, PartidoVista resultadoReal, Integer jornada) {

        /** @return true si el partido ya tiene resultado real */
        public boolean jugado() {
            return resultadoReal != null;
        }

        /** @return true si el 1-X-2 más probable fue el que pasó (solo tiene sentido si está jugado) */
        public boolean acertado() {
            return jugado() && prediccion.signoMasProbable().equals(BacktestingService.signoReal(resultadoReal));
        }
    }

    /**
     * Resultado de predecir la jornada.
     *
     * @param partidos      un elemento por partido del calendario
     * @param numero        jornada oficial que toca, o null si el calendario no la da (CSV)
     * @param sinConexion   true si no se pudo descargar y se usó el último calendario guardado
     * @param desdeApi      true si el calendario es el de la API de football-data.org
     * @param avisoApi      por qué no se pudo usar la API cuando hacía falta, o null si no hubo problema
     * @param fiabilidad    backtesting de la temporada anterior completa (null si no hay datos)
     * @param temporadaEvaluada año de inicio de la temporada usada en el backtesting
     */
    public record Jornada(List<PartidoPredicho> partidos, Integer numero, boolean sinConexion, boolean desdeApi,
                          String avisoApi, BacktestingService.Resultado fiabilidad, int temporadaEvaluada) {
    }

    private final PartidosRepository repositorio;
    private final ClienteFootballData descargas;
    private final CsvCalendarioParser calendario = new CsvCalendarioParser();
    private final ClienteApiCalendario api = new ClienteApiCalendario();

    /**
     * @param repositorio acceso a MySQL para leer los partidos jugados
     * @param descargas   cliente que descarga el calendario (fixtures.csv)
     */
    public PrediccionService(PartidosRepository repositorio, ClienteFootballData descargas) {
        this.repositorio = repositorio;
        this.descargas = descargas;
    }

    /**
     * @return las predicciones de la próxima jornada y la fiabilidad del modelo
     * @throws IOException  si no hay calendario (ni descargado ni guardado)
     * @throws SQLException si falla MySQL
     * @throws IllegalStateException si todavía no hay partidos guardados
     */
    public Jornada predecirProximaJornada() throws IOException, SQLException {
        boolean sinConexion = false;
        try {
            descargas.descargar(ClienteFootballData.URL_CALENDARIO, ARCHIVO_CALENDARIO);
        } catch (IOException error) {
            // Sin internet se usa el último calendario descargado, si existe
            if (!Files.exists(ARCHIVO_CALENDARIO)) {
                throw new IOException("no hay conexión a internet y todavía no hay ningún calendario guardado", error);
            }
            sinConexion = true;
        }
        List<PartidoPendiente> pendientes = calendario.leer(ARCHIVO_CALENDARIO);

        List<Integer> temporadas = repositorio.listarTemporadas();
        if (temporadas.isEmpty()) {
            throw new IllegalStateException("Todavía no hay partidos guardados. Espera a que termine la descarga.");
        }
        // listarTemporadas devuelve primero la más reciente
        int actual = temporadas.get(0);
        List<PartidoVista> anterior = repositorio.listarPartidos(actual - 1);
        List<PartidoVista> temporadaActual = repositorio.listarPartidos(actual);
        List<PartidoVista> historial = new ArrayList<>(anterior);
        historial.addAll(temporadaActual);

        // Mapa "local|visitante" → partido jugado, para saber rápido si un partido ya tiene resultado
        Map<String, PartidoVista> jugados = new HashMap<>();
        for (PartidoVista partido : temporadaActual) {
            jugados.put(partido.local() + "|" + partido.visitante(), partido);
        }

        // Si la jornada del CSV ya se ha jugado, se intenta saber la siguiente con la API
        boolean desdeApi = false;
        String avisoApi = null;
        Integer numero = null;
        if (jornadaTerminada(pendientes, jugados)) {
            String clave = ConexionMySql.configuracion("LALIGA_API_KEY", "api.clave");
            if (clave != null && !clave.isBlank()) {
                try {
                    ClienteApiCalendario.ProximaJornada siguiente = api.proximaJornada(clave.trim());
                    if (!siguiente.partidos().isEmpty()) {
                        pendientes = siguiente.partidos();
                        numero = siguiente.numero();
                        desdeApi = true;
                    }
                } catch (IOException error) {
                    // Si falla la API se sigue enseñando la jornada del CSV y se explica por qué
                    avisoApi = error.getMessage();
                }
            }
        }

        List<PartidoPredicho> partidos = new ArrayList<>();
        for (PartidoPendiente partido : pendientes) {
            // Un modelo por partido, entrenado solo con lo jugado antes de su fecha
            ModeloPoisson modelo = new ModeloPoisson(historial, partido.fecha());
            Prediccion prediccion = modelo.predecir(partido.fecha(), partido.local(), partido.visitante());
            PartidoVista real = jugados.get(partido.local() + "|" + partido.visitante());
            partidos.add(new PartidoPredicho(prediccion, real, partido.jornada()));
        }

        return new Jornada(partidos, numero, sinConexion, desdeApi, avisoApi,
                fiabilidad(actual - 1, anterior), actual - 1);
    }

    /**
     * Decide si la jornada del CSV ya se ha jugado y hay que pedir la siguiente a la API.
     *
     * No basta con mirar si están todos jugados: el 1/12/2026 el CSV traía los 10 partidos de la
     * jornada 14, ya jugados, y dos de la jornada 23 adelantados al 2/12. Como esos dos no tenían
     * resultado, nunca se pedía la jornada 15 (INC-14). Por eso se cuenta: si hay más partidos jugados
     * que pendientes, lo que queda son partidos sueltos de otras jornadas. La API ya los incluye junto
     * a la jornada siguiente si se juegan antes de que termine.
     *
     * Además, el CSV cambia a lo largo del día: el 2/12/2026 a las 11:42 ya no traía la jornada 14, solo los
     * dos adelantados (0 jugados y 2 pendientes), y la pantalla los enseñaba como si fueran la próxima
     * jornada (INC-22). Si el CSV no llega a una jornada completa, son partidos sueltos y también se pide
     * la jornada a la API.
     *
     * @param calendario partidos del CSV
     * @param jugados    partidos de la temporada con resultado, por "local|visitante"
     * @return true si no hay ningún partido pendiente, si hay más jugados que pendientes o si el
     *         calendario tiene menos partidos que una jornada
     */
    static boolean jornadaTerminada(List<PartidoPendiente> calendario, Map<String, PartidoVista> jugados) {
        if (calendario.size() < PARTIDOS_POR_JORNADA) {
            return true;
        }
        int conResultado = 0;
        int sinResultado = 0;
        for (PartidoPendiente partido : calendario) {
            if (jugados.containsKey(partido.local() + "|" + partido.visitante())) {
                conResultado++;
            } else {
                sinResultado++;
            }
        }
        return sinResultado == 0 || conResultado > sinResultado;
    }

    /** Backtesting de una temporada ya terminada, usando también la anterior a ella. */
    private BacktestingService.Resultado fiabilidad(int temporada, List<PartidoVista> partidosTemporada)
            throws SQLException {
        List<PartidoVista> historial = new ArrayList<>(repositorio.listarPartidos(temporada - 1));
        historial.addAll(partidosTemporada);
        return new BacktestingService().evaluar(historial, partidosTemporada);
    }
}
