package es.antesodespues.modelo.agente;

import java.util.List;

/** Lo que contesta el modelo en un paso: texto y, si quiere actuar, llamadas a herramientas. */
public record RespuestaModelo(String texto, List<Llamada> llamadas) {

    public RespuestaModelo {
        texto = texto == null ? "" : texto;
        llamadas = List.copyOf(llamadas);
    }
}
