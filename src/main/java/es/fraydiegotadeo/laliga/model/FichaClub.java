package es.fraydiegotadeo.laliga.model;

/**
 * Datos de un club que da la API de football-data.org (solo de los equipos de la temporada actual).
 * Los textos se guardan tal como los da la API; puede que alguno esté desactualizado (nombre del estadio).
 *
 * @param equipo    nombre de Football-Data ("Ath Madrid"), el mismo que se guarda en MySQL
 * @param escudoUrl dirección del escudo en PNG
 * @param fundado   año de fundación, o null si la API no lo da
 * @param estadio   nombre del estadio, o null si la API no lo da
 * @param colores   colores del club en inglés ("Red / White"), o null si la API no los da
 */
public record FichaClub(String equipo, String escudoUrl, Integer fundado, String estadio, String colores) {
}
