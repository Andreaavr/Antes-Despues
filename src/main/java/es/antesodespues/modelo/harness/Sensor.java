package es.antesodespues.modelo.harness;

import java.util.Optional;

/**
 * Comprobación del harness sobre una propuesta del agente.
 * Si falla, devuelve un mensaje que dice qué está mal y cómo arreglarlo:
 * ese mensaje vuelve al modelo como observación.
 */
@FunctionalInterface
public interface Sensor<P> {

    Optional<String> revisar(P propuesta);
}
