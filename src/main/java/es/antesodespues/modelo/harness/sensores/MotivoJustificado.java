package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A5. Cada decisión incluye un motivo breve que se enseña al jugador. */
public class MotivoJustificado implements Sensor<PropuestaPregunta> {

    static final int MINIMO = 15;
    static final int MAXIMO = 150;

    @Override
    public Optional<String> revisar(PropuestaPregunta p) {
        int largo = p.motivo().trim().length();
        if (largo < MINIMO) {
            return Optional.of("El motivo es demasiado corto. Escribe una frase de al menos " + MINIMO
                    + " caracteres que explique al jugador por qué eliges esta canción.");
        }
        if (largo > MAXIMO) {
            return Optional.of("El motivo tiene " + largo + " caracteres y no cabe en pantalla. "
                    + "Resúmelo en una frase de " + MAXIMO + " caracteres como máximo.");
        }
        return Optional.empty();
    }
}
