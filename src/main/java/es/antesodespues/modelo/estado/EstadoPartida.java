package es.antesodespues.modelo.estado;

import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.Pregunta;

/** PATRÓN ESTADO. Por defecto ninguna acción está permitida: cada estado activa las suyas. */
public interface EstadoPartida {

    default boolean presentar(Partida partida, Pregunta pregunta) {
        return false;
    }

    default boolean responder(Partida partida, int opcion) {
        return false;
    }

    default boolean continuar(Partida partida) {
        return false;
    }

    default boolean terminar(Partida partida) {
        partida.cambiarEstado(new Terminada());
        return true;
    }

    default boolean esFinal() {
        return false;
    }
}
