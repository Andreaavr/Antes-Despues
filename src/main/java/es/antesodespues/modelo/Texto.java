package es.antesodespues.modelo;

import java.text.Normalizer;
import java.util.Locale;

/** Utilidades de texto. */
public final class Texto {

    private Texto() { }

    /** Minúsculas, sin tildes ni signos: "¡Hola, Café!" -> "holacafe". */
    public static String normalizar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
    }

    public static String nombreDecada(int decada) {
        return decada >= 2000 ? "los " + decada : "los " + decada % 100;
    }
}
