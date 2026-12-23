package es.antesodespues.modelo.servicio;

import es.antesodespues.modelo.Cancion;

import java.util.Optional;

/** De dónde sale el audio de cada canción. */
public interface FuenteMusica {

    /** Vacío si no hay conexión o la canción no tiene fragmento. */
    Optional<Audio> audio(Cancion cancion);
}
