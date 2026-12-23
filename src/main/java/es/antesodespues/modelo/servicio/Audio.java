package es.antesodespues.modelo.servicio;

/** Fragmento MP3 y portada de una canción, ya descargados. La portada puede ser null. */
public record Audio(byte[] mp3, byte[] portada) { }
