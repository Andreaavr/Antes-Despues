package es.antesodespues.modelo.agente;

import java.util.Optional;

/**
 * Lo que devuelve una herramienta: una observación para el modelo y,
 * si la tarea ha terminado, el valor final.
 */
public record ResultadoHerramienta<T>(String observacion, Optional<T> valor, boolean rechazo) {

    public static <T> ResultadoHerramienta<T> observacion(String texto) {
        return new ResultadoHerramienta<>(texto, Optional.empty(), false);
    }

    /** El harness no acepta la propuesta. El texto explica qué falla y cómo arreglarlo. */
    public static <T> ResultadoHerramienta<T> rechazo(String texto) {
        return new ResultadoHerramienta<>(texto, Optional.empty(), true);
    }

    public static <T> ResultadoHerramienta<T> fin(T valor, String texto) {
        return new ResultadoHerramienta<>(texto, Optional.of(valor), false);
    }
}
