package es.antesodespues.apoyo;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.agente.ErrorModelo;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Llamada;
import es.antesodespues.modelo.agente.Mensaje;
import es.antesodespues.modelo.agente.Modelo;
import es.antesodespues.modelo.agente.RespuestaModelo;

import java.util.ArrayList;
import java.util.List;

/** Modelo de prueba: responde según un guion y guarda lo que recibe. */
public class ModeloGuionizado implements Modelo {

    private final List<Object> guion;
    private final List<List<Mensaje>> recibidas = new ArrayList<>();

    /** Cada elemento es una RespuestaModelo o un ErrorModelo. Al acabarse, repite el último. */
    public ModeloGuionizado(Object... guion) {
        this.guion = List.of(guion);
    }

    @Override
    public RespuestaModelo siguiente(List<Mensaje> conversacion, List<EsquemaHerramienta> herramientas)
            throws ErrorModelo {
        recibidas.add(List.copyOf(conversacion));
        Object paso = guion.get(Math.min(recibidas.size() - 1, guion.size() - 1));
        if (paso instanceof ErrorModelo error) {
            throw error;
        }
        return (RespuestaModelo) paso;
    }

    public List<List<Mensaje>> recibidas() {
        return recibidas;
    }

    public static RespuestaModelo llamada(String herramienta, Object... claveValor) {
        JsonObject args = new JsonObject();
        for (int i = 0; i < claveValor.length; i += 2) {
            Object v = claveValor[i + 1];
            if (v instanceof Number n) {
                args.addProperty((String) claveValor[i], n);
            } else {
                args.addProperty((String) claveValor[i], String.valueOf(v));
            }
        }
        return new RespuestaModelo("", List.of(new Llamada(herramienta, args)));
    }

    public static RespuestaModelo texto(String texto) {
        return new RespuestaModelo(texto, List.of());
    }
}
