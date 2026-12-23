package es.antesodespues.modelo.modo;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Pregunta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** ¿Quién la canta? Cuanto más difícil, más cercanos en el tiempo son los otros artistas. */
public class ModoArtista implements ModoJuego {

    private static final int OPCIONES = 4;

    @Override
    public String nombre() {
        return "Artista";
    }

    @Override
    public Pregunta crearPregunta(Cancion cancion, int dificultad, Catalogo catalogo, Random azar) {
        List<String> rivales = rivalesPorCercania(cancion, catalogo, azar);
        // Con dificultad 5 solo se eligen los más cercanos; con 1, casi cualquiera
        int candidatos = Math.min(rivales.size(), (OPCIONES - 1) + (DIFICULTAD_MAXIMA - dificultad) * 8);
        List<String> elegidos = new ArrayList<>(rivales.subList(0, candidatos));
        Collections.shuffle(elegidos, azar);

        List<String> opciones = new ArrayList<>(elegidos.subList(0, Math.min(OPCIONES - 1, elegidos.size())));
        opciones.add(cancion.artista());
        Collections.shuffle(opciones, azar);
        return new Pregunta(cancion, nombre(), "¿Quién canta esta canción?", "",
                List.copyOf(opciones), opciones.indexOf(cancion.artista()), dificultad);
    }

    private static List<String> rivalesPorCercania(Cancion cancion, Catalogo catalogo, Random azar) {
        List<Cancion> otras = new ArrayList<>(catalogo.canciones());
        Collections.shuffle(otras, azar);
        otras.sort(Comparator.comparingInt(c -> Math.abs(c.anio() - cancion.anio())));
        return otras.stream()
                .map(Cancion::artista)
                .filter(a -> !a.equals(cancion.artista()))
                .distinct()
                .toList();
    }
}
