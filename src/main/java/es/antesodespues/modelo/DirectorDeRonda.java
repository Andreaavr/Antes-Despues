package es.antesodespues.modelo;

import es.antesodespues.modelo.modo.ModoJuego;

import java.util.List;
import java.util.Optional;

/** Quien decide qué pregunta toca y redacta las pistas. */
public interface DirectorDeRonda {

    /** Vacío si ya no quedan canciones sin usar. */
    Optional<Decision> decidir(EstadoJugador jugador, List<ModoJuego> modos);

    /** Una pista que no revela título, artista ni año. */
    String pista(Pregunta pregunta);
}
