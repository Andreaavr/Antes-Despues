package es.antesodespues.modelo.modo;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Pregunta;

import java.time.Year;
import java.util.List;
import java.util.Random;

/** ¿Salió antes o después de un año? Cuanto más difícil, más cerca está ese año del real. */
public class ModoAnio implements ModoJuego {

    private static final int[] DISTANCIA = {15, 10, 7, 4, 2};

    @Override
    public String nombre() {
        return "Año";
    }

    @Override
    public Pregunta crearPregunta(Cancion cancion, int dificultad, Catalogo catalogo, Random azar) {
        int distancia = DISTANCIA[dificultad - 1];
        // Un año de referencia futuro delataría la respuesta
        boolean salioDespues = azar.nextBoolean() || cancion.anio() + distancia >= Year.now().getValue();
        int referencia = salioDespues ? cancion.anio() - distancia : cancion.anio() + distancia;
        return new Pregunta(cancion, nombre(), "¿Salió antes o después de", String.valueOf(referencia),
                List.of("Antes", "Después"), salioDespues ? 1 : 0, dificultad);
    }
}
