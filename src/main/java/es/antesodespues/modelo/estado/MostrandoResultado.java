package es.antesodespues.modelo.estado;

import es.antesodespues.modelo.Partida;

/** Se ve la solución. Al continuar, sigue la partida o termina si no quedan vidas. */
public class MostrandoResultado implements EstadoPartida {

    @Override
    public boolean continuar(Partida partida) {
        partida.cambiarEstado(partida.vidas() > 0 ? new Preparando() : new Terminada());
        return true;
    }
}
