package es.antesodespues.modelo.agente;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.List;

/** Construye el esquema JSON de los parámetros de una herramienta. */
public final class Parametros {

    private final JsonObject propiedades = new JsonObject();
    private final JsonArray requeridos = new JsonArray();

    public static Parametros nuevos() {
        return new Parametros();
    }

    public Parametros entero(String nombre, String descripcion, boolean requerido) {
        return anadir(nombre, "integer", descripcion, requerido, List.of());
    }

    public Parametros texto(String nombre, String descripcion, boolean requerido) {
        return anadir(nombre, "string", descripcion, requerido, List.of());
    }

    public Parametros opcion(String nombre, String descripcion, List<String> valores) {
        return anadir(nombre, "string", descripcion, true, valores);
    }

    private Parametros anadir(String nombre, String tipo, String descripcion,
                              boolean requerido, List<String> valores) {
        JsonObject p = new JsonObject();
        p.addProperty("type", tipo);
        p.addProperty("description", descripcion);
        if (!valores.isEmpty()) {
            JsonArray lista = new JsonArray();
            valores.forEach(lista::add);
            p.add("enum", lista);
        }
        propiedades.add(nombre, p);
        if (requerido) {
            requeridos.add(nombre);
        }
        return this;
    }

    public JsonObject json() {
        JsonObject esquema = new JsonObject();
        esquema.addProperty("type", "object");
        esquema.add("properties", propiedades.deepCopy());
        esquema.add("required", requeridos.deepCopy());
        return esquema;
    }
}
