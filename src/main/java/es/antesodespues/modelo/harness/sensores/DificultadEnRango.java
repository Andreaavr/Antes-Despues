package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A4. La dificultad está dentro del rango del nivel elegido por el jugador. */
public class DificultadEnRango implements Sensor<PropuestaPregunta> {

    private final Nivel nivel;

    public DificultadEnRango(Nivel nivel) {
        this.nivel = nivel;
    }

    @Override
    public Optional<String> revisar(PropuestaPregunta p) {
        return nivel.admite(p.dificultad()) ? Optional.empty()
                : Optional.of("En nivel " + nivel.nombre() + " la dificultad debe ser un entero entre "
                        + nivel.dificultadMinima() + " y " + nivel.dificultadMaxima()
                        + "; has enviado " + p.dificultad() + ".");
    }
}
