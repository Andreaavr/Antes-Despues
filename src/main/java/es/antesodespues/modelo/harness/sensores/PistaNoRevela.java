package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Texto;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A6. Una pista no puede contener números, el título ni el artista. */
public class PistaNoRevela implements Sensor<String> {

    private final Cancion cancion;

    public PistaNoRevela(Cancion cancion) {
        this.cancion = cancion;
    }

    @Override
    public Optional<String> revisar(String pista) {
        String texto = Texto.normalizar(pista);
        if (pista.matches("(?s).*\\d.*")) {
            return Optional.of("La pista contiene números, y podrían revelar el año. Escríbela sin números.");
        }
        if (contiene(texto, cancion.titulo()) || contiene(texto, cancion.artista())) {
            return Optional.of("La pista revela el título o el artista. Usa solo el género y el país.");
        }
        return Optional.empty();
    }

    private static boolean contiene(String texto, String dato) {
        String buscado = Texto.normalizar(dato);
        return buscado.length() >= 3 && texto.contains(buscado);
    }
}
