package es.antesodespues.modelo.servicio;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Texto;

import java.io.IOException;
import java.time.Duration;
import java.util.Optional;

/** Busca en Deezer el fragmento de 30 segundos y la portada. */
class DeezerClient {

    record Resultado(String urlAudio, String urlPortada) { }

    /** El enlace de audio caduca, por eso se pide en cada ronda y no se guarda. */
    Optional<Resultado> buscar(Cancion cancion) throws IOException, InterruptedException {
        String consulta = cancion.artista() + " " + cancion.titulo();
        String json = Http.get("https://api.deezer.com/search?limit=15&q=" + Http.codificar(consulta),
                Duration.ofSeconds(8));
        return elegir(json, cancion);
    }

    static Optional<Resultado> elegir(String json, Cancion cancion) {
        JsonArray datos = JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("data");
        if (datos == null) {
            return Optional.empty();
        }
        for (JsonElement e : datos) {
            JsonObject pista = e.getAsJsonObject();
            String audio = texto(pista, "preview");
            // Comparar artista y título evita karaokes y versiones de otros
            boolean mismoArtista = Texto.normalizar(texto(pista.getAsJsonObject("artist"), "name"))
                    .equals(Texto.normalizar(cancion.artista()));
            boolean mismoTitulo = Texto.normalizar(texto(pista, "title"))
                    .startsWith(Texto.normalizar(cancion.titulo()));
            if (!audio.isEmpty() && mismoArtista && mismoTitulo) {
                return Optional.of(new Resultado(audio, texto(pista.getAsJsonObject("album"), "cover_medium")));
            }
        }
        return Optional.empty();
    }

    private static String texto(JsonObject objeto, String campo) {
        return objeto == null || !objeto.has(campo) || objeto.get(campo).isJsonNull()
                ? "" : objeto.get(campo).getAsString();
    }
}
