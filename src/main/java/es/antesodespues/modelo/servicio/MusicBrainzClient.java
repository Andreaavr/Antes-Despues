package es.antesodespues.modelo.servicio;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Texto;

import java.io.IOException;
import java.time.Duration;
import java.util.OptionalInt;

/** Consulta en MusicBrainz el año de la primera publicación. */
class MusicBrainzClient {

    OptionalInt primerAnio(Cancion c) throws IOException, InterruptedException {
        String consulta = "recording:\"" + c.titulo().replace("\"", "")
                + "\" AND artist:\"" + c.artista().replace("\"", "") + "\"";
        String json = Http.get("https://musicbrainz.org/ws/2/recording?fmt=json&limit=100&query="
                + Http.codificar(consulta), Duration.ofSeconds(15));
        return menorAnio(json, c);
    }

    static OptionalInt menorAnio(String json, Cancion c) {
        OptionalInt menor = OptionalInt.empty();
        for (JsonElement e : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("recordings")) {
            JsonObject grabacion = e.getAsJsonObject();
            String titulo = grabacion.has("title") ? grabacion.get("title").getAsString() : "";
            String fecha = grabacion.has("first-release-date") ? grabacion.get("first-release-date").getAsString() : "";
            if (!fecha.matches("\\d{4}.*") || !Texto.normalizar(titulo).equals(Texto.normalizar(c.titulo()))) {
                continue;
            }
            int anio = Integer.parseInt(fecha.substring(0, 4));
            if (menor.isEmpty() || anio < menor.getAsInt()) {
                menor = OptionalInt.of(anio);
            }
        }
        return menor;
    }
}
