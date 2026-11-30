package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.model.NombresEquipos;
import es.fraydiegotadeo.laliga.model.PartidoVista;
import es.fraydiegotadeo.laliga.service.EstadisticasEquipoService;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla "Equipos": balance, racha y medias por partido de un equipo en la temporada elegida,
 * separando lo que hace en casa y fuera. Los cálculos los hace EstadisticasEquipoService.
 */
public final class VistaEquipos {

    private final ComboBox<String> selectorEquipo = new ComboBox<>();
    private final Label balance = new Label();
    private final Label detalle = new Label();
    private final HBox racha = new HBox(6);
    private final TableView<EstadisticasEquipoService.Fila> tabla = new TableView<>();
    private final VBox raiz;

    private List<PartidoVista> partidos = new ArrayList<>();

    public VistaEquipos() {
        // El selector guarda el nombre de Football-Data ("Ath Madrid") y enseña el completo
        selectorEquipo.setConverter(new StringConverter<>() {
            @Override
            public String toString(String equipo) {
                if (equipo == null) {
                    return "";
                }
                return NombresEquipos.completo(equipo);
            }

            @Override
            public String fromString(String texto) {
                return null; // No se usa: el selector no deja escribir
            }
        });
        selectorEquipo.setPromptText("Elige un equipo");
        selectorEquipo.setPrefWidth(260);
        selectorEquipo.setOnAction(evento -> mostrarEquipo());

        Tablas.agregarColumna(tabla, "ESTADÍSTICA", EstadisticasEquipoService.Fila::estadistica, 170)
                .getStyleClass().add("celda-negrita");
        Tablas.agregarColumnaCentrada(tabla, "EN CASA", fila -> fila.casa().texto(), 150);
        Tablas.agregarColumnaCentrada(tabla, "FUERA", fila -> fila.fuera().texto(), 150);
        Tablas.agregarColumnaCentrada(tabla, "TOTAL", fila -> fila.total().texto(), 150)
                .getStyleClass().add("celda-negrita");
        Tablas.agregarColumnaCentrada(tabla, "PARTIDOS CON DATO", fila -> String.valueOf(fila.total().partidos()), 150);
        tabla.setPlaceholder(new Label("Cargando equipos..."));
        Tablas.ajustarAlAncho(tabla);

        Label aviso = new Label("Medias por partido: «a favor - en contra». Por ejemplo, en Goles «1,50 - 0,80» son "
                + "1,5 goles marcados y 0,8 recibidos por partido. Si la fuente no tiene un dato en un partido, "
                + "ese partido no cuenta (N/D no es 0); por eso se indica con cuántos partidos se ha calculado.");
        aviso.getStyleClass().add("texto-suave");
        aviso.setWrapText(true);

        raiz = new VBox(12, selectorEquipo, crearResumen(), tabla, aviso);
        VBox.setVgrow(tabla, Priority.ALWAYS);
    }

    /** Tarjeta de arriba: puntos, balance de resultados y racha de los últimos partidos. */
    private Node crearResumen() {
        Label titulo = new Label("BALANCE DE LA TEMPORADA");
        titulo.getStyleClass().add("resumen-titulo");
        balance.getStyleClass().add("resumen-numero");
        detalle.getStyleClass().add("texto-suave");

        Label tituloRacha = new Label("ÚLTIMOS PARTIDOS");
        tituloRacha.getStyleClass().add("resumen-titulo");
        racha.setAlignment(Pos.CENTER_LEFT);

        VBox izquierda = new VBox(2, titulo, balance, detalle);
        VBox derecha = new VBox(8, tituloRacha, racha);
        HBox tarjeta = new HBox(60, izquierda, derecha);
        tarjeta.getStyleClass().add("tarjeta");
        return tarjeta;
    }

    public Node getRaiz() {
        return raiz;
    }

    /** Recibe los partidos de la temporada. Si el equipo elegido sigue en ella, se mantiene. */
    public void mostrar(List<PartidoVista> partidosTemporada) {
        partidos = partidosTemporada;
        String elegido = selectorEquipo.getValue();
        List<String> equipos = EstadisticasEquipoService.equipos(partidosTemporada);
        selectorEquipo.getItems().setAll(equipos);
        if (elegido != null && equipos.contains(elegido)) {
            selectorEquipo.setValue(elegido);
        } else if (!equipos.isEmpty()) {
            selectorEquipo.setValue(equipos.get(0));
        }
        mostrarEquipo();
    }

    /** Calcula y enseña las estadísticas del equipo elegido. */
    private void mostrarEquipo() {
        String equipo = selectorEquipo.getValue();
        if (equipo == null) {
            return;
        }
        EstadisticasEquipoService.Resumen resumen = EstadisticasEquipoService.resumen(partidos, equipo);
        balance.setText(resumen.puntos() + " puntos");
        detalle.setText(resumen.jugados() + " jugados (" + resumen.enCasa() + " en casa y " + resumen.fuera()
                + " fuera) · " + resumen.victorias() + " victorias, " + resumen.empates() + " empates y "
                + resumen.derrotas() + " derrotas");

        racha.getChildren().clear();
        for (String signo : resumen.racha()) {
            Label chip = new Label(signo);
            chip.getStyleClass().addAll("chip-racha", claseRacha(signo));
            racha.getChildren().add(chip);
        }

        tabla.setItems(FXCollections.observableArrayList(EstadisticasEquipoService.medias(partidos, equipo)));
    }

    /** Color del resultado: verde si ganó, gris si empató y rojo si perdió. */
    private static String claseRacha(String signo) {
        if (signo.equals("V")) {
            return "chip-acierto";
        }
        if (signo.equals("E")) {
            return "chip-empate";
        }
        return "chip-fallo";
    }
}
