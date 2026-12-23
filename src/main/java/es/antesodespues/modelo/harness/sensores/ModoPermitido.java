package es.antesodespues.modelo.harness.sensores;

import es.antesodespues.modelo.harness.ContextoRonda;
import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.Optional;

/** A3. Solo se usan los modos que ha elegido el jugador. */
public class ModoPermitido implements Sensor<PropuestaPregunta> {

    private final ContextoRonda contexto;

    public ModoPermitido(ContextoRonda contexto) {
        this.contexto = contexto;
    }

    @Override
    public Optional<String> revisar(PropuestaPregunta p) {
        return contexto.modo(p.modo()).isPresent() ? Optional.empty()
                : Optional.of("El modo «" + p.modo() + "» no está permitido. Modos permitidos: "
                        + String.join(", ", contexto.nombresModos()) + ".");
    }
}
