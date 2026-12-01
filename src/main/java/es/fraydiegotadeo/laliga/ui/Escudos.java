package es.fraydiegotadeo.laliga.ui;

import es.fraydiegotadeo.laliga.model.NombresEquipos;
import es.fraydiegotadeo.laliga.service.ClubesService;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

/**
 * Escudo de un equipo para ponerlo al lado de su nombre en cualquier pantalla.
 *
 * Si el escudo está descargado (data/escudos, ver ClubesService) se enseña la imagen; si no (sin clave de la
 * API, sin internet o si falló la descarga), un círculo con las iniciales, para que no quede un hueco.
 */
public final class Escudos {

    /**
     * Imágenes ya leídas del disco, por "equipo|tamaño". Una tabla puede pedir el mismo escudo muchas
     * veces al hacer scroll y así cada archivo solo se lee una vez.
     */
    private static final Map<String, Image> IMAGENES = new HashMap<>();

    private Escudos() {
    }

    /**
     * @param equipo nombre de Football-Data ("Ath Madrid")
     * @param tamano lado en píxeles
     * @return el escudo, o un círculo con las iniciales si no está descargado
     */
    public static Node icono(String equipo, double tamano) {
        Image imagen = imagen(equipo, tamano);
        if (imagen != null) {
            ImageView vista = new ImageView(imagen);
            vista.setFitWidth(tamano);
            vista.setFitHeight(tamano);
            // preserveRatio: no deforma los escudos que no son cuadrados
            vista.setPreserveRatio(true);
            // El ImageView se mete en un StackPane del tamaño fijo para que todos los nombres queden alineados
            StackPane caja = new StackPane(vista);
            caja.setMinSize(tamano, tamano);
            caja.setPrefSize(tamano, tamano);
            return caja;
        }
        Label iniciales = new Label(iniciales(NombresEquipos.completo(equipo)));
        iniciales.getStyleClass().add("escudo-iniciales");
        iniciales.setMinSize(tamano, tamano);
        iniciales.setPrefSize(tamano, tamano);
        iniciales.setMaxSize(tamano, tamano);
        iniciales.setStyle("-fx-background-radius: " + tamano / 2 + "; -fx-font-size: " + tamano * 0.4 + "px;");
        return iniciales;
    }

    /** Escudo pequeño y nombre completo, juntos en una fila (para tablas y tarjetas). */
    public static HBox conNombre(String equipo, double tamano, String claseTexto) {
        Label nombre = new Label(NombresEquipos.completo(equipo));
        if (claseTexto != null) {
            nombre.getStyleClass().add(claseTexto);
        }
        HBox fila = new HBox(8, icono(equipo, tamano), nombre);
        fila.setAlignment(Pos.CENTER_LEFT);
        return fila;
    }

    /** Lee la imagen del disco la primera vez y después la devuelve de la memoria. null si no existe. */
    private static Image imagen(String equipo, double tamano) {
        String clave = equipo + "|" + tamano;
        if (IMAGENES.containsKey(clave)) {
            return IMAGENES.get(clave);
        }
        Path archivo = ClubesService.archivoEscudo(equipo);
        Image imagen = null;
        if (Files.exists(archivo)) {
            // Se carga ya reducida al doble del tamaño (true, true = mantener proporción y suavizar):
            // ocupa menos memoria y se ve nítida en pantallas con zoom
            imagen = new Image(archivo.toUri().toString(), tamano * 2, tamano * 2, true, true);
            if (imagen.isError()) {
                imagen = null;
            }
        }
        IMAGENES.put(clave, imagen);
        return imagen;
    }

    /** Se llama después de descargar escudos nuevos, para que se vuelvan a buscar en el disco. */
    public static void olvidarCache() {
        IMAGENES.clear();
    }

    /**
     * Iniciales para el círculo: la primera letra de las dos primeras palabras importantes.
     * "Real Sociedad" → "RS", "Albacete" → "AL", "Deportivo de La Coruña" → "DL".
     */
    static String iniciales(String nombre) {
        String letras = "";
        for (String palabra : nombre.split(" ")) {
            // Se saltan las palabras cortas en minúscula ("de", "la") porque no dicen nada del equipo
            if (palabra.isEmpty() || (palabra.length() <= 3 && Character.isLowerCase(palabra.charAt(0)))) {
                continue;
            }
            letras += Character.toUpperCase(palabra.charAt(0));
            if (letras.length() == 2) {
                return letras;
            }
        }
        if (letras.length() == 1 && nombre.length() > 1) {
            // Una sola palabra: sus dos primeras letras
            return nombre.substring(0, 2).toUpperCase();
        }
        return letras;
    }
}
