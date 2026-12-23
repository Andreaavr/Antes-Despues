package es.antesodespues.modelo.modo;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Pregunta;

import java.util.Random;

/**
 * PATRÓN ESTRATEGIA. Cada modo sabe crear su tipo de pregunta y cuál es la respuesta correcta.
 * Para añadir un modo basta con una clase nueva registrada en Main.
 */
public interface ModoJuego {

    int DIFICULTAD_MAXIMA = 5;

    String nombre();

    /** @param dificultad de 1 (fácil) a DIFICULTAD_MAXIMA */
    Pregunta crearPregunta(Cancion cancion, int dificultad, Catalogo catalogo, Random azar);
}
