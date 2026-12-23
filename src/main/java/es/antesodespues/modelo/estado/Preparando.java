package es.antesodespues.modelo.estado;

import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.Pregunta;

/** Se está eligiendo la canción. Solo se puede presentar una pregunta. */
public class Preparando implements EstadoPartida {

    @Override
    public boolean presentar(Partida partida, Pregunta pregunta) {
        partida.ponerPregunta(pregunta);
        partida.cambiarEstado(new Escuchando());
        return true;
    }
}
