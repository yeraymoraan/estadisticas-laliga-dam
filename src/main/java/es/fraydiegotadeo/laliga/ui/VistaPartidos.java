package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.model.PartidoVista;
import es.fraydiegotadeo.laliga.service.FiltroPartidos;
import es.fraydiegotadeo.laliga.service.JornadasService;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Pantalla "Partidos": los partidos de una temporada organizados por jornadas.
 * Con algún filtro (equipo, casa/fuera o fechas) se ven todos los partidos de la temporada que lo cumplen.
 */
public final class VistaPartidos {

    private final TableView<PartidoVista> tabla = new TableView<>();
    private final TextField buscador = new TextField();
    private final ComboBox<Integer> selectorJornada = new ComboBox<>();
    private final Button anterior = new Button("‹");
    private final Button siguiente = new Button("›");
    private final ComboBox<FiltroPartidos.Campo> selectorCampo = new ComboBox<>();
    private final DatePicker desde = new DatePicker();
    private final DatePicker hasta = new DatePicker();
    private final Button quitarFiltros = new Button("Quitar filtros");
    private final Label resumen = new Label();
    private final TableColumn<PartidoVista, String> columnaJornada;
    private final VBox raiz;

    /** Jornadas de la temporada y, para cada partido, el número de su jornada. */
    private List<JornadasService.Jornada> jornadas = new ArrayList<>();
    private final Map<PartidoVista, Integer> jornadaDePartido = new HashMap<>();
    private List<PartidoVista> todos = new ArrayList<>();

    /** Crea la tabla, la barra de jornadas y la de filtros. Los partidos llegan con mostrar(). */
    public VistaPartidos() {
        // Con ajustarAlAncho el ancho es solo una proporción: al salir la barra de desplazamiento vertical
        // (más de 10 partidos con un filtro) las columnas encogen y "10" se veía como "…" (INC-21).
        // El ancho mínimo sí lo respeta JavaFX al repartir el ancho
        columnaJornada = Tablas.agregarColumnaCentrada(tabla, "J",
                partido -> String.valueOf(jornadaDePartido.get(partido)), 38);
        columnaJornada.setMinWidth(44);
        Tablas.agregarColumna(tabla, "FECHA", partido -> Tablas.fecha(partido.fecha()), 100);
        Tablas.agregarColumnaEquipo(tabla, "LOCAL", PartidoVista::local, 215);
        Tablas.agregarColumnaCentrada(tabla, "FINAL", PartidoVista::resultado, 85)
                .getStyleClass().add("celda-negrita");
        Tablas.agregarColumnaEquipo(tabla, "VISITANTE", PartidoVista::visitante, 215);
        Tablas.agregarColumnaCentrada(tabla, "REMATES", PartidoVista::remates, 88);
        Tablas.agregarColumnaCentrada(tabla, "A PUERTA", PartidoVista::rematesPuerta, 88);
        Tablas.agregarColumnaCentrada(tabla, "CÓRNERS", PartidoVista::corners, 92);
        Tablas.agregarColumnaCentrada(tabla, "AMARILLAS", PartidoVista::amarillas, 92);
        Tablas.agregarColumnaCentrada(tabla, "ROJAS", PartidoVista::rojas, 66);
        Tablas.agregarColumnaCentrada(tabla, "FALTAS", PartidoVista::faltas, 70);
        tabla.setPlaceholder(new Label("Cargando partidos..."));
        Tablas.ajustarAlAncho(tabla);

        Label aviso = new Label("Desde la 2023/24 la jornada es la oficial (football-data.org). En las temporadas "
                + "anteriores se calcula con los partidos que lleva cada equipo: un aplazado sale en la jornada en la que se jugó.");
        aviso.getStyleClass().add("texto-suave");
        aviso.setWrapText(true);

        raiz = new VBox(12, crearBarra(), crearFiltros(), tabla, aviso);
        VBox.setVgrow(tabla, Priority.ALWAYS);
    }

    /** Barra de arriba: ‹ Jornada 13 › y el número de partidos que se ven. */
    private HBox crearBarra() {
        // El selector guarda el número (13) pero enseña "Jornada 13"
        selectorJornada.setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer numero) {
                if (numero == null) {
                    return "";
                }
                return "Jornada " + numero;
            }

            @Override
            public Integer fromString(String texto) {
                return null; // No se usa: el selector no deja escribir
            }
        });
        selectorJornada.setOnAction(evento -> filtrar());
        anterior.getStyleClass().add("boton-flecha");
        siguiente.getStyleClass().add("boton-flecha");
        anterior.setOnAction(evento -> moverJornada(-1));
        siguiente.setOnAction(evento -> moverJornada(1));

        resumen.getStyleClass().add("texto-suave");
        HBox barra = new HBox(8, anterior, selectorJornada, siguiente, resumen);
        barra.setAlignment(Pos.CENTER_LEFT);
        return barra;
    }

    /** Segunda barra: equipo, casa o fuera, fechas y el botón para quitar los filtros. */
    private HBox crearFiltros() {
        buscador.setPromptText("Buscar equipo...");
        buscador.getStyleClass().add("buscador");
        buscador.setPrefWidth(240);
        // Listener: cada vez que cambia el texto del buscador se vuelve a filtrar la tabla
        buscador.textProperty().addListener((propiedad, textoAnterior, textoNuevo) -> filtrar());

        selectorCampo.getItems().setAll(FiltroPartidos.Campo.values());
        selectorCampo.setValue(FiltroPartidos.Campo.TODOS);
        selectorCampo.setOnAction(evento -> filtrar());

        // Las fechas solo se eligen en el calendario (no editable) para que no se pueda escribir una fecha mal
        for (DatePicker fecha : List.of(desde, hasta)) {
            fecha.setEditable(false);
            fecha.setPrefWidth(140);
            fecha.setOnAction(evento -> filtrar());
        }
        desde.setPromptText("Desde");
        hasta.setPromptText("Hasta");

        quitarFiltros.getStyleClass().add("boton-flecha");
        quitarFiltros.setOnAction(evento -> limpiarFiltros());

        // Con la ventana en su tamaño mínimo no cabe todo y el HBox encogía el desplegable y el botón hasta
        // cortar su texto («Quitar …», INC-26). USE_PREF_SIZE: no pueden ser más estrechos de lo que necesitan;
        // el que encoge es el buscador, que sigue funcionando aunque sea más corto
        selectorCampo.setMinWidth(Region.USE_PREF_SIZE);
        desde.setMinWidth(Region.USE_PREF_SIZE);
        hasta.setMinWidth(Region.USE_PREF_SIZE);
        quitarFiltros.setMinWidth(Region.USE_PREF_SIZE);

        Region hueco = new Region();
        HBox.setHgrow(hueco, Priority.ALWAYS);
        HBox filtros = new HBox(8, buscador, selectorCampo, desde, hasta, hueco, quitarFiltros);
        filtros.setAlignment(Pos.CENTER_LEFT);
        return filtros;
    }

    /** Deja todos los filtros vacíos y vuelve a la vista por jornadas. */
    private void limpiarFiltros() {
        buscador.clear();
        selectorCampo.setValue(FiltroPartidos.Campo.TODOS);
        desde.setValue(null);
        hasta.setValue(null);
        filtrar();
    }

    /** @return el contenedor de la pantalla, para ponerlo en la ventana */
    public Node getRaiz() {
        return raiz;
    }

    /**
     * Recibe los partidos de una temporada, los reparte en jornadas y enseña la última.
     *
     * @param oficiales jornada oficial de cada partido ("local|visitante"), si se conoce
     */
    public void mostrar(List<PartidoVista> partidosTemporada, Map<String, Integer> oficiales) {
        todos = partidosTemporada;
        jornadas = JornadasService.agrupar(partidosTemporada, oficiales);
        jornadaDePartido.clear();
        List<Integer> numeros = new ArrayList<>();
        for (JornadasService.Jornada jornada : jornadas) {
            numeros.add(jornada.numero());
            for (PartidoVista partido : jornada.partidos()) {
                jornadaDePartido.put(partido, jornada.numero());
            }
        }
        selectorJornada.getItems().setAll(numeros);
        if (!numeros.isEmpty()) {
            // Por defecto la última jornada jugada, que es la que más interesa
            selectorJornada.setValue(numeros.get(numeros.size() - 1));
        }
        filtrar();
    }

    /** Pasa a la jornada anterior (-1) o a la siguiente (+1), si existe. */
    private void moverJornada(int salto) {
        int posicion = selectorJornada.getItems().indexOf(selectorJornada.getValue()) + salto;
        if (posicion >= 0 && posicion < selectorJornada.getItems().size()) {
            selectorJornada.setValue(selectorJornada.getItems().get(posicion));
        }
    }

    /**
     * Sin filtros se ven los partidos de la jornada elegida.
     * Con algún filtro se ven todos los partidos de la temporada que lo cumplen (lo calcula FiltroPartidos).
     */
    private void filtrar() {
        String equipo = buscador.getText() == null ? "" : buscador.getText().trim();
        LocalDate fechaDesde = desde.getValue();
        LocalDate fechaHasta = hasta.getValue();
        boolean hayFiltros = !equipo.isEmpty() || fechaDesde != null || fechaHasta != null;
        List<PartidoVista> visibles = new ArrayList<>();

        if (!hayFiltros) {
            Integer numero = selectorJornada.getValue();
            for (JornadasService.Jornada jornada : jornadas) {
                if (numero != null && jornada.numero() == numero) {
                    visibles.addAll(jornada.partidos());
                }
            }
            resumen.setText(contarPartidos(visibles.size()));
        } else if (fechaDesde != null && fechaHasta != null && fechaDesde.isAfter(fechaHasta)) {
            resumen.setText("La fecha \"desde\" es posterior a \"hasta\"");
        } else {
            visibles = FiltroPartidos.filtrar(todos, equipo, selectorCampo.getValue(), fechaDesde, fechaHasta);
            resumen.setText(contarPartidos(visibles.size()) + " de la temporada con estos filtros");
        }

        // Casa o fuera solo tiene sentido si se ha escrito un equipo
        selectorCampo.setDisable(equipo.isEmpty());
        // Mientras se filtra no tiene sentido cambiar de jornada
        selectorJornada.setDisable(hayFiltros);
        anterior.setDisable(hayFiltros);
        siguiente.setDisable(hayFiltros);
        quitarFiltros.setDisable(!hayFiltros);
        // Sin filtros todos los partidos son de la jornada elegida arriba y la columna J repetía el mismo
        // número en cada fila (INC-27). Con filtros sí hace falta, porque salen partidos de varias jornadas
        columnaJornada.setVisible(hayFiltros);
        tabla.setItems(FXCollections.observableArrayList(visibles));
    }

    /** "1 partido" o "N partidos", para no escribir "1 partidos". */
    private static String contarPartidos(int numero) {
        if (numero == 1) {
            return "1 partido";
        }
        return numero + " partidos";
    }
}
