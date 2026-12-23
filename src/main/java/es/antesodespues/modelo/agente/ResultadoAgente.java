package es.antesodespues.modelo.agente;

import java.util.Optional;

/** Cómo ha terminado una tarea: el valor (si lo hay), los pasos usados y las propuestas rechazadas. */
public record ResultadoAgente<T>(Optional<T> valor, int pasos, int rechazos, String fallo) {

    static <T> ResultadoAgente<T> exito(T valor, int pasos, int rechazos) {
        return new ResultadoAgente<>(Optional.of(valor), pasos, rechazos, "");
    }

    static <T> ResultadoAgente<T> fallo(int pasos, int rechazos, String motivo) {
        return new ResultadoAgente<>(Optional.empty(), pasos, rechazos, motivo);
    }
}
