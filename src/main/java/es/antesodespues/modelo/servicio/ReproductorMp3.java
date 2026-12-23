package es.antesodespues.modelo.servicio;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.Player;

import java.io.ByteArrayInputStream;

/** Reproduce MP3 con JLayer en un hilo aparte. */
public class ReproductorMp3 implements Reproductor {

    private Player actual;

    @Override
    public synchronized void reproducir(byte[] mp3) {
        parar();
        try {
            Player nuevo = new Player(new ByteArrayInputStream(mp3));
            actual = nuevo;
            Thread hilo = new Thread(() -> {
                try {
                    nuevo.play();
                } catch (JavaLayerException e) {
                    System.err.println("Error al reproducir: " + e);
                }
            }, "reproductor");
            hilo.setDaemon(true);
            hilo.start();
        } catch (JavaLayerException e) {
            System.err.println("No se puede reproducir: " + e);
        }
    }

    @Override
    public synchronized void parar() {
        if (actual != null) {
            actual.close();
            actual = null;
        }
    }
}
