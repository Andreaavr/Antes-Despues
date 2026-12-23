package es.antesodespues.modelo.servicio;

import es.antesodespues.modelo.Cancion;

import java.io.IOException;
import java.time.Duration;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * PATRÓN FACHADA. Única puerta de entrada a los servicios de música:
 * el resto del programa no sabe que existen Deezer ni MusicBrainz.
 */
public class MusicaFacade implements FuenteMusica {

    private final DeezerClient deezer = new DeezerClient();
    private final MusicBrainzClient musicBrainz = new MusicBrainzClient();

    @Override
    public Optional<Audio> audio(Cancion cancion) {
        try {
            Optional<DeezerClient.Resultado> r = deezer.buscar(cancion);
            if (r.isEmpty()) {
                return Optional.empty();
            }
            byte[] mp3 = Http.descargar(r.get().urlAudio(), Duration.ofSeconds(10));
            return Optional.of(new Audio(mp3, portada(r.get().urlPortada())));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (IOException | RuntimeException e) {
            System.err.println("Sin audio para " + cancion.titulo() + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    private static byte[] portada(String url) throws InterruptedException {
        try {
            return url.isEmpty() ? null : Http.descargar(url, Duration.ofSeconds(5));
        } catch (IOException e) {
            return null; // sin portada se puede jugar igual
        }
    }

    public OptionalInt primerAnio(Cancion cancion) throws IOException, InterruptedException {
        return musicBrainz.primerAnio(cancion);
    }
}
