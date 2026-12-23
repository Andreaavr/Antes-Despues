package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.harness.ContextoRonda;
import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A2. Una canción no puede salir dos veces en la misma partida. */
public class CancionNoRepetida implements Sensor<PropuestaPregunta> {

    private final ContextoRonda contexto;

    public CancionNoRepetida(ContextoRonda contexto) {
        this.contexto = contexto;
    }

    @Override
    public Optional<String> revisar(PropuestaPregunta p) {
        Optional<Cancion> cancion = contexto.catalogo().porId(p.id());
        if (cancion.isEmpty() || !contexto.jugador().historial().usadas().contains(cancion.get())) {
            return Optional.empty();
        }
        return Optional.of("La canción id=" + p.id() + " («" + cancion.get().titulo()
                + "») ya ha salido en esta partida. Llama a buscar_canciones para ver las que quedan.");
    }
}
