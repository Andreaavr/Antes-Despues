package es.antesodespues.modelo.servicio;

/** Reproduce audio. Solo suena uno a la vez. */
public interface Reproductor {

    void reproducir(byte[] mp3);

    void parar();
}
