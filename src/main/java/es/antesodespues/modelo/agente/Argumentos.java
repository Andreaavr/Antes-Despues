package es.antesodespues.modelo.agente;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.Optional;

/** Lee argumentos del modelo con tolerancia: "3", 3 y 3.0 son el mismo entero. */
public final class Argumentos {

    private Argumentos() { }

    public static Optional<Integer> entero(JsonObject argumentos, String nombre) {
        return valor(argumentos, nombre).flatMap(v -> {
            try {
                double numero = Double.parseDouble(v.getAsString().trim());
                return numero == Math.rint(numero) ? Optional.of((int) numero) : Optional.empty();
            } catch (NumberFormatException | UnsupportedOperationException e) {
                return Optional.empty();
            }
        });
    }

    public static Optional<String> texto(JsonObject argumentos, String nombre) {
        return valor(argumentos, nombre)
                .filter(JsonElement::isJsonPrimitive)
                .map(JsonElement::getAsString)
                .filter(s -> !s.isBlank());
    }

    private static Optional<JsonElement> valor(JsonObject argumentos, String nombre) {
        if (argumentos == null || !argumentos.has(nombre) || argumentos.get(nombre).isJsonNull()) {
            return Optional.empty();
        }
        return Optional.of(argumentos.get(nombre));
    }
}
