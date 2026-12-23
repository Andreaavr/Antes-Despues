package es.antesodespues.modelo.harness;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/** Guías del harness: las instrucciones del agente, guardadas en src/main/resources/guias. */
public final class Guias {

    private Guias() { }

    public static String cargar(String nombre) {
        try (InputStream entrada = Guias.class.getResourceAsStream("/guias/" + nombre + ".md")) {
            if (entrada == null) {
                throw new IllegalStateException("No existe la guía " + nombre + ".md");
            }
            return new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
