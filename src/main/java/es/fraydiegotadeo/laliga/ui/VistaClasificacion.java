package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.service.ClasificacionService;
import javafx.collections.FXCollections;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/** Pantalla "Clasificación" de la temporada seleccionada, con las zonas europeas y de descenso. */
public final class VistaClasificacion {

    private final TableView<ClasificacionService.Fila> tabla = new TableView<>();
    private final HBox leyenda = Tablas.crearLeyendaZonas();
    private final VBox raiz;
    /** Se colorean las zonas solo en la temporada en curso (INC-15). */
    private boolean colorearZonas = true;

    /** Crea la tabla con sus columnas y la leyenda de colores. Los datos llegan con mostrar(). */
    public VistaClasificacion() {
        tabla.getColumns().add(Tablas.crearColumnaPosicion(() -> colorearZonas));
        Tablas.agregarColumnaEquipo(tabla, "EQUIPO", ClasificacionService.Fila::equipo, 230);
        Tablas.agregarColumnaCentrada(tabla, "PJ", fila -> String.valueOf(fila.jugados()), 60);
        Tablas.agregarColumnaCentrada(tabla, "V", fila -> String.valueOf(fila.victorias()), 55);
        Tablas.agregarColumnaCentrada(tabla, "E", fila -> String.valueOf(fila.empates()), 55);
        Tablas.agregarColumnaCentrada(tabla, "D", fila -> String.valueOf(fila.derrotas()), 55);
        Tablas.agregarColumnaCentrada(tabla, "GF", fila -> String.valueOf(fila.golesFavor()), 60);
        Tablas.agregarColumnaCentrada(tabla, "GC", fila -> String.valueOf(fila.golesContra()), 60);
        Tablas.agregarColumnaCentrada(tabla, "DG", fila -> conSigno(fila.diferencia()), 60);
        Tablas.agregarColumnaCentrada(tabla, "PTS", fila -> String.valueOf(fila.puntos()), 65)
                .getStyleClass().add("celda-negrita");
        // El puesto sale del número de fila, así que no se deja reordenar la tabla pulsando en las columnas
        for (TableColumn<ClasificacionService.Fila, ?> columna : tabla.getColumns()) {
            columna.setSortable(false);
        }
        tabla.setPlaceholder(new Label("Cargando clasificación..."));
        Tablas.ajustarAlAncho(tabla);

        raiz = new VBox(12, tabla, leyenda);
        VBox.setVgrow(tabla, Priority.ALWAYS);
    }

    /** @return el contenedor de la pantalla, para ponerlo en el centro de la ventana */
    public Node getRaiz() {
        return raiz;
    }

    /**
     * Muestra la clasificación ya calculada.
     *
     * @param filas    la clasificación ordenada
     * @param enCurso  true si es la temporada en curso: solo entonces se colorean las zonas
     */
    public void mostrar(List<ClasificacionService.Fila> filas, boolean enCurso) {
        colorearZonas = enCurso;
        // La leyenda solo se ve en la temporada en curso, que es la única con colores.
        // setManaged(false) hace que lo oculto no deje un hueco en blanco.
        leyenda.setVisible(enCurso);
        leyenda.setManaged(enCurso);
        tabla.setItems(FXCollections.observableArrayList(filas));
        // Las celdas ya creadas no se repintan solas al cambiar colorearZonas
        tabla.refresh();
    }

    /** Diferencia de goles con signo: +12, 0, -5. */
    private static String conSigno(int numero) {
        if (numero > 0) {
            return "+" + numero;
        }
        return String.valueOf(numero);
    }
}
