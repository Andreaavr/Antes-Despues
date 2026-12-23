package es.antesodespues.modelo.ia;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Llamada;
import es.antesodespues.modelo.agente.Mensaje;
import es.antesodespues.modelo.agente.Parametros;
import es.antesodespues.modelo.agente.RespuestaModelo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModeloOllamaTest {

    @Test
    void leeLlamadasConArgumentosComoObjetoOComoTexto() { // A12
        RespuestaModelo r = ModeloOllama.leer("{\"message\":{\"role\":\"assistant\",\"content\":\"\","
                + "\"tool_calls\":[{\"function\":{\"name\":\"buscar_canciones\",\"arguments\":{\"decada\":1980}}},"
                + "{\"function\":{\"name\":\"presentar_pregunta\",\"arguments\":\"{\\\"id\\\":3}\"}}]}}");
        assertEquals(2, r.llamadas().size());
        assertEquals("buscar_canciones", r.llamadas().get(0).nombre());
        assertEquals(1980, r.llamadas().get(0).argumentos().get("decada").getAsInt());
        assertEquals(3, r.llamadas().get(1).argumentos().get("id").getAsInt());
    }

    @Test
    void leeRespuestasSoloDeTexto() { // A12
        RespuestaModelo r = ModeloOllama.leer("{\"message\":{\"role\":\"assistant\",\"content\":\"Hola\"}}");
        assertEquals("Hola", r.texto());
        assertTrue(r.llamadas().isEmpty());
    }

    @Test
    void construyeLaPeticionConHerramientasYResultados() { // A12
        JsonObject args = new JsonObject();
        args.addProperty("decada", 1980);
        List<Mensaje> conversacion = List.of(Mensaje.sistema("Guía"), Mensaje.usuario("Objetivo"),
                Mensaje.asistente("", List.of(new Llamada("buscar_canciones", args))),
                Mensaje.resultado("buscar_canciones", "id=3 | Mecano"));
        EsquemaHerramienta esquema = new EsquemaHerramienta("buscar_canciones", "Busca",
                Parametros.nuevos().entero("decada", "Década", false).json());
        JsonObject peticion = ModeloOllama.peticion("qwen2.5:7b", conversacion, List.of(esquema));

        assertEquals("qwen2.5:7b", peticion.get("model").getAsString());
        assertEquals(false, peticion.get("stream").getAsBoolean());
        assertEquals("30m", peticion.get("keep_alive").getAsString(), "El modelo debe seguir cargado entre rondas");
        assertEquals(300, peticion.getAsJsonObject("options").get("num_predict").getAsInt());
        var mensajes = peticion.getAsJsonArray("messages");
        assertEquals("system", mensajes.get(0).getAsJsonObject().get("role").getAsString());
        assertEquals("buscar_canciones", mensajes.get(2).getAsJsonObject().getAsJsonArray("tool_calls")
                .get(0).getAsJsonObject().getAsJsonObject("function").get("name").getAsString());
        assertEquals("tool", mensajes.get(3).getAsJsonObject().get("role").getAsString());
        assertEquals("buscar_canciones", mensajes.get(3).getAsJsonObject().get("tool_name").getAsString());
        var tool = peticion.getAsJsonArray("tools").get(0).getAsJsonObject();
        assertEquals("function", tool.get("type").getAsString());
        assertEquals("integer", tool.getAsJsonObject("function").getAsJsonObject("parameters")
                .getAsJsonObject("properties").getAsJsonObject("decada").get("type").getAsString());
    }
}
