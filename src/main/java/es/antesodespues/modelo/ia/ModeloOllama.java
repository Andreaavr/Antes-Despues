package es.antesodespues.modelo.ia;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import es.antesodespues.modelo.agente.ErrorModelo;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Llamada;
import es.antesodespues.modelo.agente.Mensaje;
import es.antesodespues.modelo.agente.Modelo;
import es.antesodespues.modelo.agente.RespuestaModelo;
import es.antesodespues.modelo.servicio.Http;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * PATRÓN ADAPTADOR. Traduce la interfaz Modelo del agente a la API /api/chat de Ollama
 * (un modelo de lenguaje existente que se ejecuta en tu ordenador).
 * Si mañana se usa otro proveedor, solo cambia esta clase.
 */
public class ModeloOllama implements Modelo {

    public static final String URL_LOCAL = "http://localhost:11434";
    /** Cuánto tiempo mantiene Ollama el modelo en memoria entre llamadas. */
    static final String MANTENER_CARGADO = "30m";
    /** Máximo de palabras (tokens) por respuesta: una llamada a herramienta ocupa poco. */
    static final int MAXIMO_TOKENS = 300;

    private final String url;
    private final String modelo;
    private final Duration espera;

    public ModeloOllama(String url, String modelo, Duration espera) {
        this.url = url;
        this.modelo = modelo;
        this.espera = espera;
    }

    /** ¿Está Ollama abierto y tiene descargado ese modelo? */
    public static boolean disponible(String url, String modelo) {
        try {
            JsonArray modelos = JsonParser.parseString(Http.get(url + "/api/tags", Duration.ofSeconds(3)))
                    .getAsJsonObject().getAsJsonArray("models");
            for (JsonElement m : modelos) {
                String nombre = m.getAsJsonObject().get("name").getAsString();
                if (nombre.equals(modelo) || nombre.equals(modelo + ":latest")) {
                    return true;
                }
            }
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }

    /**
     * Carga el modelo en memoria para que la primera ronda no espere a que se cargue.
     * Tarda lo mismo que esa carga, así que conviene llamarlo en segundo plano.
     */
    public void calentar() {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("model", modelo);
        cuerpo.addProperty("keep_alive", MANTENER_CARGADO);
        try {
            Http.post(url + "/api/generate", cuerpo.toString(), Duration.ofMinutes(3));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException e) {
            System.err.println("No se pudo precargar el modelo: " + e.getMessage());
        }
    }

    @Override
    public RespuestaModelo siguiente(List<Mensaje> conversacion, List<EsquemaHerramienta> herramientas)
            throws ErrorModelo {
        try {
            String peticion = peticion(modelo, conversacion, herramientas).toString();
            return leer(Http.post(url + "/api/chat", peticion, espera));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ErrorModelo("interrumpido", e);
        } catch (IOException | RuntimeException e) {
            throw new ErrorModelo(e.getMessage() == null ? e.toString() : e.getMessage(), e);
        }
    }

    static JsonObject peticion(String modelo, List<Mensaje> conversacion, List<EsquemaHerramienta> herramientas) {
        JsonObject cuerpo = new JsonObject();
        cuerpo.addProperty("model", modelo);
        cuerpo.addProperty("stream", false);
        cuerpo.addProperty("keep_alive", MANTENER_CARGADO);
        JsonArray mensajes = new JsonArray();
        conversacion.forEach(m -> mensajes.add(convertir(m)));
        cuerpo.add("messages", mensajes);
        JsonArray tools = new JsonArray();
        for (EsquemaHerramienta h : herramientas) {
            JsonObject funcion = new JsonObject();
            funcion.addProperty("name", h.nombre());
            funcion.addProperty("description", h.descripcion());
            funcion.add("parameters", h.parametros());
            JsonObject tool = new JsonObject();
            tool.addProperty("type", "function");
            tool.add("function", funcion);
            tools.add(tool);
        }
        cuerpo.add("tools", tools);
        JsonObject opciones = new JsonObject();
        opciones.addProperty("temperature", 0.4);
        opciones.addProperty("num_predict", MAXIMO_TOKENS);
        cuerpo.add("options", opciones);
        return cuerpo;
    }

    private static JsonObject convertir(Mensaje m) {
        JsonObject json = new JsonObject();
        json.addProperty("role", switch (m.rol()) {
            case SISTEMA -> "system";
            case USUARIO -> "user";
            case ASISTENTE -> "assistant";
            case HERRAMIENTA -> "tool";
        });
        json.addProperty("content", m.texto());
        if (m.herramienta() != null) {
            json.addProperty("tool_name", m.herramienta());
        }
        if (!m.llamadas().isEmpty()) {
            JsonArray llamadas = new JsonArray();
            for (Llamada l : m.llamadas()) {
                JsonObject funcion = new JsonObject();
                funcion.addProperty("name", l.nombre());
                funcion.add("arguments", l.argumentos());
                JsonObject llamada = new JsonObject();
                llamada.add("function", funcion);
                llamadas.add(llamada);
            }
            json.add("tool_calls", llamadas);
        }
        return json;
    }

    static RespuestaModelo leer(String json) {
        JsonObject mensaje = JsonParser.parseString(json).getAsJsonObject().getAsJsonObject("message");
        if (mensaje == null) {
            throw new IllegalStateException("Respuesta de Ollama sin mensaje: " + json);
        }
        String texto = mensaje.has("content") && !mensaje.get("content").isJsonNull()
                ? mensaje.get("content").getAsString() : "";
        List<Llamada> llamadas = new ArrayList<>();
        if (mensaje.has("tool_calls") && mensaje.get("tool_calls").isJsonArray()) {
            for (JsonElement e : mensaje.getAsJsonArray("tool_calls")) {
                JsonObject funcion = e.getAsJsonObject().getAsJsonObject("function");
                llamadas.add(new Llamada(funcion.get("name").getAsString(), argumentos(funcion.get("arguments"))));
            }
        }
        return new RespuestaModelo(texto, llamadas);
    }

    /** Algunos modelos envían los argumentos como objeto y otros como texto JSON. */
    private static JsonObject argumentos(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return new JsonObject();
        }
        if (e.isJsonObject()) {
            return e.getAsJsonObject();
        }
        try {
            JsonElement leido = JsonParser.parseString(e.getAsString());
            return leido.isJsonObject() ? leido.getAsJsonObject() : new JsonObject();
        } catch (RuntimeException error) {
            return new JsonObject();
        }
    }
}
