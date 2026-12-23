package es.antesodespues.modelo.estado;

import es.antesodespues.modelo.Partida;

/** Suena la canción. Solo se puede responder, y una sola vez. */
public class Escuchando implements EstadoPartida {

    @Override
    public boolean responder(Partida partida, int opcion) {
        partida.anotarRespuesta(partida.pregunta().esCorrecta(opcion));
        partida.cambiarEstado(new MostrandoResultado());
        return true;
    }
}
