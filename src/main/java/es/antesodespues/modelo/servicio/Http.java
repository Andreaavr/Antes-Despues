package es.antesodespues.modelo.servicio;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Peticiones HTTP comunes a Deezer, MusicBrainz y Ollama. */
public final class Http {

    /** MusicBrainz exige un nombre de aplicación y un contacto: pon aquí tu correo. */
    private static final String USER_AGENT = "AntesODespues/2.0 (https://github.com/Andreaavr/Antes-Despues.git)";

    private static final HttpClient CLIENTE = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private Http() { }

    public static String get(String url, Duration espera) throws IOException, InterruptedException {
        return new String(enviar(peticion(url, espera).GET().build()), StandardCharsets.UTF_8);
    }

    public static byte[] descargar(String url, Duration espera) throws IOException, InterruptedException {
        return enviar(peticion(url, espera).GET().build());
    }

    public static String post(String url, String json, Duration espera) throws IOException, InterruptedException {
        HttpRequest peticion = peticion(url, espera)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return new String(enviar(peticion), StandardCharsets.UTF_8);
    }

    public static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8);
    }

    private static HttpRequest.Builder peticion(String url, Duration espera) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(espera).header("User-Agent", USER_AGENT);
    }

    private static byte[] enviar(HttpRequest peticion) throws IOException, InterruptedException {
        HttpResponse<byte[]> r = CLIENTE.send(peticion, HttpResponse.BodyHandlers.ofByteArray());
        if (r.statusCode() != 200) {
            throw new IOException("HTTP " + r.statusCode() + " en " + peticion.uri().getHost() + ": "
                    + new String(r.body(), StandardCharsets.UTF_8));
        }
        return r.body();
    }
}
