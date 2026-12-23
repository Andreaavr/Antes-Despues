package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A6. Una pista tiene como máximo 30 palabras. */
public class PistaBreve implements Sensor<String> {

    static final int MAXIMO = 30;

    @Override
    public Optional<String> revisar(String pista) {
        int palabras = pista.trim().split("\\s+").length;
        return palabras <= MAXIMO ? Optional.empty()
                : Optional.of("La pista tiene " + palabras + " palabras. Acórtala a " + MAXIMO + " como máximo.");
    }
}
