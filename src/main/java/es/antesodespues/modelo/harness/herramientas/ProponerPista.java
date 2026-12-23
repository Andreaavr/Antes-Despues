package es.antesodespues.modelo.harness.herramientas;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.agente.Argumentos;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Herramienta;
import es.antesodespues.modelo.agente.Parametros;
import es.antesodespues.modelo.agente.ResultadoHerramienta;
import es.antesodespues.modelo.harness.Sensor;

import java.util.List;
import java.util.Optional;

/** Puerta de salida de las pistas: solo se entregan si pasan los sensores. */
public class ProponerPista implements Herramienta<String> {

    public static final String NOMBRE = "proponer_pista";

    private final List<Sensor<String>> sensores;

    public ProponerPista(List<Sensor<String>> sensores) {
        this.sensores = List.copyOf(sensores);
    }

    @Override
    public EsquemaHerramienta esquema() {
        return new EsquemaHerramienta(NOMBRE, "Entrega la pista para el jugador.",
                Parametros.nuevos().texto("texto", "La pista, en una frase.", true).json());
    }

    @Override
    public ResultadoHerramienta<String> ejecutar(JsonObject argumentos) {
        Optional<String> pista = Argumentos.texto(argumentos, "texto");
        if (pista.isEmpty()) {
            return ResultadoHerramienta.rechazo("Falta el campo texto con la pista.");
        }
        List<String> errores = sensores.stream().map(s -> s.revisar(pista.get())).flatMap(Optional::stream).toList();
        if (!errores.isEmpty()) {
            return ResultadoHerramienta.rechazo("Pista rechazada por el harness:\n- "
                    + String.join("\n- ", errores) + "\nCorrígela y vuelve a llamar a " + NOMBRE + ".");
        }
        return ResultadoHerramienta.fin(pista.get().trim(), "Pista aceptada.");
    }
}
