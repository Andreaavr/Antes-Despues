package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A1. Solo se aceptan canciones del catálogo. */
public class CancionExiste implements Sensor<PropuestaPregunta> {

    private final Catalogo catalogo;

    public CancionExiste(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    @Override
    public Optional<String> revisar(PropuestaPregunta p) {
        return catalogo.porId(p.id()).isPresent() ? Optional.empty()
                : Optional.of("No existe ninguna canción con id=" + p.id()
                        + ". Usa un id de los que devuelve buscar_canciones.");
    }
}
