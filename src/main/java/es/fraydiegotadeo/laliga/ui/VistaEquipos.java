package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.model.FichaClub;
import es.fraydiegotadeo.laliga.model.NombresEquipos;
import es.fraydiegotadeo.laliga.model.PartidoVista;
import es.fraydiegotadeo.laliga.service.ClubesService;
import es.fraydiegotadeo.laliga.service.EstadisticasEquipoService;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Pantalla "Equipos": ficha de un equipo en la temporada elegida.
 * - Cabecera: escudo, nombre y datos del club (fundación, estadio y colores, de football-data.org).
 * - Balance: puntos, victorias, empates, derrotas y los últimos 5 resultados.
 * - Gráfico de los puntos acumulados partido a partido y tabla de medias a favor y en contra, en casa, fuera y
 *   en total.
 * - Lista de sus partidos con los dos equipos, el resultado y si fue victoria, empate o derrota.
 * Los cálculos los hace EstadisticasEquipoService; esta clase solo los pinta.
 */
public final class VistaEquipos {

    /** Colores que da la API en inglés → español. Los que no estén se muestran tal cual. */
    private static final Map<String, String> COLORES = new HashMap<>();

    static {
        COLORES.put("Black", "negro");
        COLORES.put("Blue", "azul");
        COLORES.put("Crimson", "granate");
        COLORES.put("Green", "verde");
        COLORES.put("Navy Blue", "azul marino");
        COLORES.put("Orange", "naranja");
        COLORES.put("Purple", "morado");
        COLORES.put("Red", "rojo");
        COLORES.put("Sky Blue", "celeste");
        COLORES.put("White", "blanco");
        COLORES.put("Yellow", "amarillo");
    }

    private final ComboBox<String> selectorEquipo = new ComboBox<>();
    private final HBox escudo = new HBox();
    private final Label nombre = new Label();
    private final Label datosClub = new Label();
    private final Label balance = new Label();
    private final Label detalle = new Label();
    private final HBox racha = new HBox(6);
    private final VBox cajaRacha = new VBox(8);
    private final NumberAxis ejePartidos = new NumberAxis();
    private final NumberAxis ejePuntos = new NumberAxis();
    private final LineChart<Number, Number> grafico = new LineChart<>(ejePartidos, ejePuntos);
    /** Se ve en lugar del gráfico cuando el equipo no jugó esa temporada (no hay puntos que dibujar). */
    private final Label sinGrafico = new Label();
    // Textos que se ven en las tablas vacías; cambian según el equipo (textoSinPartidos)
    private final Label sinMedias = new Label();
    private final Label sinPartidos = new Label();
    private final TableView<EstadisticasEquipoService.Fila> tablaMedias = new TableView<>();
    private final TableView<PartidoVista> tablaPartidos = new TableView<>();
    private final ScrollPane raiz;

    private List<PartidoVista> partidos = new ArrayList<>();
    private Map<String, FichaClub> fichas = new HashMap<>();
    /** Equipo que se está enseñando; lo usa la columna V / E / D de la tabla de partidos. */
    private String equipoActual;

    /** Crea el selector de equipo, el gráfico y las tablas. Los datos llegan con mostrar() y mostrarFichas(). */
    public VistaEquipos() {
        prepararSelector();
        prepararGrafico();
        prepararTablaMedias();
        prepararTablaPartidos();

        // Gráfico y medias uno al lado del otro, cada uno con la mitad del ancho
        // StackPane pone el gráfico y el aviso uno encima del otro; solo se ve uno de los dos
        VBox cajaGrafico = tarjeta("PUNTOS PARTIDO A PARTIDO", new StackPane(grafico, sinGrafico));
        VBox cajaMedias = tarjeta("MEDIAS POR PARTIDO", tablaMedias);
        // El gráfico ocupa el ancho que sobre; la tabla de medias necesita al menos 600 px para no cortar los números
        HBox.setHgrow(cajaGrafico, Priority.ALWAYS);
        cajaGrafico.setPrefWidth(0);
        cajaMedias.setMinWidth(600);
        HBox fila = new HBox(16, cajaGrafico, cajaMedias);

        VBox contenido = new VBox(14, selectorEquipo, crearCabecera(), fila,
                tarjeta("PARTIDOS DE LA TEMPORADA", tablaPartidos));
        contenido.getStyleClass().add("contenido-ficha");

        // ScrollPane: la ficha es más alta que la ventana, así se puede bajar con la rueda del ratón
        raiz = new ScrollPane(contenido);
        raiz.setFitToWidth(true);
        raiz.getStyleClass().add("sin-fondo");
    }

    /** Selector de equipo con el escudo al lado de cada nombre de la lista. */
    private void prepararSelector() {
        selectorEquipo.setPromptText("Elige un equipo");
        selectorEquipo.setPrefWidth(280);
        // Cada elemento de la lista (y el elegido) se pinta con una celda propia para poner el escudo
        selectorEquipo.setCellFactory(lista -> new CeldaEquipo());
        selectorEquipo.setButtonCell(new CeldaEquipo());
        selectorEquipo.setOnAction(evento -> mostrarEquipo());
    }

    /** Celda del selector: el escudo como imagen (graphic) y el nombre completo como texto. */
    private static final class CeldaEquipo extends ListCell<String> {
        @Override
        protected void updateItem(String equipo, boolean vacia) {
            super.updateItem(equipo, vacia);
            if (vacia || equipo == null) {
                setGraphic(null);
                setText(null);
            } else {
                setGraphic(Escudos.icono(equipo, 20));
                setText(NombresEquipos.completo(equipo));
            }
        }
    }

    private void prepararGrafico() {
        ejePartidos.setLabel("Partidos jugados");
        ejePuntos.setLabel("Puntos");
        grafico.setLegendVisible(false);
        grafico.setAnimated(false);
        grafico.setPrefHeight(320);
        sinGrafico.setVisible(false);
        // El texto es largo: se parte en varias líneas centradas para que quepa en la tarjeta
        sinGrafico.setWrapText(true);
        sinGrafico.setTextAlignment(TextAlignment.CENTER);
        sinGrafico.setMaxWidth(300);
        sinMedias.setWrapText(true);
        sinMedias.setTextAlignment(TextAlignment.CENTER);
        sinMedias.setMaxWidth(400);
    }

    private void prepararTablaMedias() {
        Tablas.agregarColumna(tablaMedias, "ESTADÍSTICA", EstadisticasEquipoService.Fila::estadistica, 130)
                .getStyleClass().add("celda-negrita");
        // Antes cada celda era "a favor - en contra" y se leía como "local - visitante" (INC-29):
        // ahora cada media tiene su columna con su nombre
        agregarColumnaMedia("EN CASA", EstadisticasEquipoService.Fila::casa);
        agregarColumnaMedia("FUERA", EstadisticasEquipoService.Fila::fuera);
        TableColumn<EstadisticasEquipoService.Fila, String> total =
                agregarColumnaMedia("TOTAL", EstadisticasEquipoService.Fila::total);
        // La negrita va en las subcolumnas, que son las que tienen las celdas con los números
        for (TableColumn<EstadisticasEquipoService.Fila, ?> subcolumna : total.getColumns()) {
            subcolumna.getStyleClass().add("celda-negrita");
        }
        Tablas.agregarColumnaCentrada(tablaMedias, "N.º", fila -> String.valueOf(fila.total().partidos()), 45);
        tablaMedias.setPlaceholder(sinMedias);
        // Con el título en dos filas (EN CASA y debajo FAVOR / CONTRA) hace falta más alto para las 7 filas
        tablaMedias.setPrefHeight(340);
        Tablas.ajustarAlAncho(tablaMedias);
    }

    /**
     * Columna de una zona (en casa, fuera o total) con dos subcolumnas: FAVOR y CONTRA.
     * Function es una función que recibe la fila y devuelve la media de esa zona (por ejemplo Fila::casa).
     *
     * @return la columna de arriba, por si hay que darle algún estilo
     */
    private TableColumn<EstadisticasEquipoService.Fila, String> agregarColumnaMedia(String nombre,
            Function<EstadisticasEquipoService.Fila, EstadisticasEquipoService.Media> media) {
        TableColumn<EstadisticasEquipoService.Fila, String> favor =
                Tablas.crearColumna("FAVOR", fila -> media.apply(fila).textoFavor(), 65);
        TableColumn<EstadisticasEquipoService.Fila, String> contra =
                Tablas.crearColumna("CONTRA", fila -> media.apply(fila).textoContra(), 65);
        TableColumn<EstadisticasEquipoService.Fila, String> zona = new TableColumn<>(nombre);
        zona.getColumns().addAll(favor, contra);
        // celda-centrada en la de arriba centra su título; en las de abajo, el título y los números
        zona.getStyleClass().add("celda-centrada");
        favor.getStyleClass().add("celda-centrada");
        contra.getStyleClass().add("celda-centrada");
        tablaMedias.getColumns().add(zona);
        return zona;
    }

    private void prepararTablaPartidos() {
        // Los dos equipos y las cifras en orden local - visitante, igual que en la pantalla Partidos
        Tablas.agregarColumna(tablaPartidos, "FECHA", partido -> Tablas.fecha(partido.fecha()), 100);
        Tablas.agregarColumnaEquipo(tablaPartidos, "LOCAL", PartidoVista::local, 200);
        Tablas.agregarColumnaCentrada(tablaPartidos, "FINAL", PartidoVista::resultado, 80)
                .getStyleClass().add("celda-negrita");
        Tablas.agregarColumnaEquipo(tablaPartidos, "VISITANTE", PartidoVista::visitante, 200);
        TableColumn<PartidoVista, String> signo = Tablas.agregarColumnaCentrada(tablaPartidos, "",
                partido -> EstadisticasEquipoService.signo(partido, equipoActual), 60);
        // La columna del resultado V / E / D se pinta como un cuadradito de color, igual que la racha
        signo.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(String valor, boolean vacia) {
                super.updateItem(valor, vacia);
                if (vacia || valor == null) {
                    setGraphic(null);
                } else {
                    setGraphic(chipResultado(valor));
                }
            }
        });
        Tablas.agregarColumnaCentrada(tablaPartidos, "CÓRNERS", PartidoVista::corners, 85);
        Tablas.agregarColumnaCentrada(tablaPartidos, "AMARILLAS", PartidoVista::amarillas, 85);
        tablaPartidos.setPlaceholder(sinPartidos);
        tablaPartidos.setPrefHeight(420);
        Tablas.ajustarAlAncho(tablaPartidos);
    }

    /** Tarjeta de arriba: escudo grande y datos del club a la izquierda, balance y racha a la derecha. */
    private Node crearCabecera() {
        nombre.getStyleClass().add("titulo-equipo");
        datosClub.getStyleClass().add("texto-suave");
        datosClub.setWrapText(true);
        VBox identidad = new VBox(4, nombre, datosClub);
        identidad.setAlignment(Pos.CENTER_LEFT);
        HBox izquierda = new HBox(16, escudo, identidad);
        izquierda.setAlignment(Pos.CENTER_LEFT);

        Label tituloBalance = new Label("BALANCE DE LA TEMPORADA");
        tituloBalance.getStyleClass().add("resumen-titulo");
        balance.getStyleClass().add("resumen-numero");
        detalle.getStyleClass().add("texto-suave");
        VBox cajaBalance = new VBox(2, tituloBalance, balance, detalle);
        cajaBalance.setMinWidth(Region.USE_PREF_SIZE);

        Label tituloRacha = new Label("ÚLTIMOS PARTIDOS");
        tituloRacha.getStyleClass().add("resumen-titulo");
        racha.setAlignment(Pos.CENTER_LEFT);
        cajaRacha.getChildren().addAll(tituloRacha, racha);

        Region hueco = new Region();
        HBox.setHgrow(hueco, Priority.ALWAYS);
        HBox cabecera = new HBox(40, izquierda, hueco, cajaBalance, cajaRacha);
        cabecera.setAlignment(Pos.CENTER_LEFT);
        cabecera.getStyleClass().add("tarjeta");
        return cabecera;
    }

    /** Tarjeta blanca con un título pequeño arriba. */
    private static VBox tarjeta(String titulo, Node contenido) {
        Label etiqueta = new Label(titulo);
        etiqueta.getStyleClass().add("resumen-titulo");
        VBox caja = new VBox(10, etiqueta, contenido);
        caja.getStyleClass().add("tarjeta");
        return caja;
    }

    /** @return el contenedor de la pantalla, para ponerlo en el centro de la ventana */
    public Node getRaiz() {
        return raiz;
    }

    /** Recibe los datos de los clubes (escudo, fundación...) descargados de football-data.org. */
    public void mostrarFichas(Map<String, FichaClub> fichasClubes) {
        fichas = fichasClubes;
        mostrarEquipo();
    }

    /**
     * Recibe los partidos de la temporada. El equipo elegido se mantiene aunque esa temporada no jugara
     * en Primera: antes se cambiaba solo al primero de la lista y parecía que la pantalla se había
     * equivocado de equipo (INC-13). Solo la primera vez, sin equipo elegido, se pone el primero.
     */
    public void mostrar(List<PartidoVista> partidosTemporada) {
        partidos = partidosTemporada;
        String elegido = selectorEquipo.getValue();
        List<String> equipos = EstadisticasEquipoService.equipos(partidosTemporada);
        // Un ComboBox con celdas propias se queda en blanco si el valor no está en su lista,
        // así que el equipo elegido se añade al final aunque esa temporada no jugara
        List<String> lista = new ArrayList<>(equipos);
        if (elegido != null && !lista.contains(elegido)) {
            lista.add(elegido);
        }
        // Se pone una lista nueva en vez de cambiar la de antes (getItems().setAll): con setAll, si el
        // equipo se había elegido en la lista desplegable, JavaFX dejaba el selector en blanco
        selectorEquipo.setItems(FXCollections.observableArrayList(lista));
        if (elegido != null) {
            selectorEquipo.setValue(elegido);
        } else if (!lista.isEmpty()) {
            selectorEquipo.setValue(lista.get(0));
        }
        mostrarEquipo();
    }

    /** Calcula y enseña la ficha del equipo elegido. */
    private void mostrarEquipo() {
        String equipo = selectorEquipo.getValue();
        if (equipo == null) {
            return;
        }
        equipoActual = equipo;

        escudo.getChildren().setAll(Escudos.icono(equipo, 72));
        nombre.setText(NombresEquipos.completo(equipo));
        datosClub.setText(textoClub(equipo, fichas.get(equipo)));

        EstadisticasEquipoService.Resumen resumen = EstadisticasEquipoService.resumen(partidos, equipo);
        racha.getChildren().clear();
        // Sin partidos no hay "últimos partidos": se oculta la caja (managed false = no ocupa sitio)
        cajaRacha.setVisible(resumen.jugados() > 0);
        cajaRacha.setManaged(resumen.jugados() > 0);
        if (resumen.jugados() == 0) {
            // El equipo no estaba en Primera esa temporada: se dice claramente en vez de enseñar "0 puntos"
            balance.setText("No jugó en Primera");
            detalle.setText("Elige otro equipo de la lista o cambia de temporada.");
            String texto = textoSinPartidos(equipo);
            sinGrafico.setText(texto);
            sinMedias.setText(texto);
            sinPartidos.setText(texto);
            tablaMedias.getItems().clear();
        } else {
            balance.setText(resumen.puntos() + " puntos");
            detalle.setText(resumen.jugados() + " jugados (" + resumen.enCasa() + " en casa y " + resumen.fuera()
                    + " fuera)\n" + resumen.victorias() + " victorias, " + resumen.empates() + " empates y "
                    + resumen.derrotas() + " derrotas");
            for (String signo : resumen.racha()) {
                racha.getChildren().add(chipResultado(signo));
            }
            tablaMedias.setItems(FXCollections.observableArrayList(EstadisticasEquipoService.medias(partidos, equipo)));
        }

        // Sin partidos el gráfico solo enseñaba unos ejes vacíos: se cambia por el aviso
        grafico.setVisible(resumen.jugados() > 0);
        sinGrafico.setVisible(resumen.jugados() == 0);
        mostrarGrafico(EstadisticasEquipoService.evolucionPuntos(partidos, equipo));
        tablaPartidos.setItems(FXCollections.observableArrayList(EstadisticasEquipoService.partidosDe(partidos, equipo)));
        // La columna V / E / D depende del equipo elegido, no solo del partido. Un partido entre los dos equipos
        // (Athletic - Barcelona) es el mismo objeto en las dos listas y, si cae en la misma fila, JavaFX no la
        // vuelve a pintar: se quedaba con lo calculado para el equipo de antes (INC-29). refresh() repinta todas
        tablaPartidos.refresh();
    }

    /**
     * Qué se dice de un equipo que esa temporada no estaba en Primera, en vez de "sin partidos".
     * Todos los equipos del histórico se fundaron antes de 1993, así que si no estaban en Primera
     * jugaban en una división inferior (la aplicación solo tiene los partidos de Primera). La excepción
     * son los cinco clubes que desaparecieron (Logroñés, Lleida...): después ya no jugaban, y como no
     * tenemos la fecha de cada desaparición se dicen las dos posibilidades para no afirmar algo falso.
     *
     * @param equipo nombre de Football-Data
     * @return el texto que sale en el gráfico y en las tablas vacías
     */
    static String textoSinPartidos(String equipo) {
        if (ClubesService.escudoDeHeredero(equipo)) {
            return "Esta temporada no estaba en Primera: jugaba en una división inferior o el club ya había "
                    + "desaparecido. Aquí solo están los partidos de Primera.";
        }
        return "Esta temporada jugó en una división inferior. Aquí solo están los partidos de Primera.";
    }

    /** Una línea con los puntos acumulados: en el eje X el número de partido y en el Y los puntos. */
    private void mostrarGrafico(List<Integer> evolucion) {
        XYChart.Series<Number, Number> serie = new XYChart.Series<>();
        serie.getData().add(new XYChart.Data<>(0, 0));
        for (int i = 0; i < evolucion.size(); i++) {
            serie.getData().add(new XYChart.Data<>(i + 1, evolucion.get(i)));
        }
        grafico.getData().setAll(List.of(serie));

        // Escalas fijas con números enteros: con la automática salían "2,5 partidos" o "17,5 puntos"
        int jugados = evolucion.size();
        int puntos = 0;
        if (!evolucion.isEmpty()) {
            puntos = evolucion.get(evolucion.size() - 1);
        }
        ejePartidos.setAutoRanging(false);
        ejePartidos.setLowerBound(0);
        ejePartidos.setUpperBound(Math.max(jugados, 1));
        ejePartidos.setTickUnit(jugados <= 20 ? 2 : 5);
        ejePuntos.setAutoRanging(false);
        ejePuntos.setLowerBound(0);
        // El máximo se redondea hacia arriba al siguiente múltiplo de 5 (19 → 20, 20 → 25)
        ejePuntos.setUpperBound((puntos / 5 + 1) * 5);
        ejePuntos.setTickUnit(puntos <= 50 ? 5 : 10);
        ejePartidos.setMinorTickVisible(false);
        ejePuntos.setMinorTickVisible(false);
    }

    /**
     * "Fundado en 1903 · Estadio actual: Estadio Wanda Metropolitano · Colores: rojo, blanco y azul".
     * Los equipos que bajaron antes de 2023 no tienen ficha en football-data.org; solo su escudo (TheSportsDB).
     * Para ellos no se escribe nada (INC-28), salvo el aviso de que el escudo es el de otro club si desapareció.
     * El estadio es el de ahora aunque se mire una temporada antigua (el Atlético jugaba en el Calderón
     * en 1995/96), por eso se dice "actual" (INC-16).
     */
    static String textoClub(String equipo, FichaClub ficha) {
        if (ficha == null) {
            if (ClubesService.escudoDeHeredero(equipo)) {
                return "El club desapareció: el escudo es el del club que se fundó después en su ciudad";
            }
            return "";
        }
        List<String> partes = new ArrayList<>();
        if (ficha.fundado() != null) {
            partes.add("Fundado en " + ficha.fundado());
        }
        if (ficha.estadio() != null) {
            partes.add("Estadio actual: " + ficha.estadio());
        }
        if (ficha.colores() != null) {
            partes.add("Colores: " + traducirColores(ficha.colores()));
        }
        return String.join(" · ", partes);
    }

    /** "Red / White / Blue" → "rojo, blanco y azul". */
    static String traducirColores(String colores) {
        String[] partes = colores.split("/");
        List<String> traducidos = new ArrayList<>();
        for (String parte : partes) {
            String color = parte.trim();
            traducidos.add(COLORES.getOrDefault(color, color));
        }
        if (traducidos.size() == 1) {
            return traducidos.get(0);
        }
        // Todos menos el último separados por comas y el último con "y"
        String ultimo = traducidos.remove(traducidos.size() - 1);
        return String.join(", ", traducidos) + " y " + ultimo;
    }

    /** Cuadradito V (verde), E (gris) o D (rojo). */
    private static Label chipResultado(String signo) {
        Label chip = new Label(signo);
        chip.getStyleClass().add("chip-racha");
        if (signo.equals("V")) {
            chip.getStyleClass().add("chip-acierto");
        } else if (signo.equals("E")) {
            chip.getStyleClass().add("chip-empate");
        } else {
            chip.getStyleClass().add("chip-fallo");
        }
        return chip;
    }

}
