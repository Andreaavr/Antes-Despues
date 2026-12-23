package es.antesodespues.modelo.estado;

import es.antesodespues.modelo.Partida;

/** Fin de la partida. No admite ninguna acción. */
public class Terminada implements EstadoPartida {

    @Override
    public boolean terminar(Partida partida) {
        return false;
    }

    @Override
    public boolean esFinal() {
        return true;
    }
}
