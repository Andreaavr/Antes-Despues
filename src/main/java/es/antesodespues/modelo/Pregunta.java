package es.antesodespues.modelo;

import java.util.List;

/**
 * Una pregunta con sus opciones. "correcta" es la posición de la opción buena.
 * @param destacado dato que la vista muestra en grande (el año de referencia), o vacío
 */
public record Pregunta(Cancion cancion, String modo, String enunciado, String destacado,
                       List<String> opciones, int correcta, int dificultad) {

    public boolean esCorrecta(int opcion) {
        return opcion == correcta;
    }
}
