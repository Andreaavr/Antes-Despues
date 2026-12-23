package es.antesodespues.modelo.agente;

import java.util.List;

/** Un modelo de lenguaje: dada la conversación y las herramientas, decide el siguiente paso. */
public interface Modelo {

    RespuestaModelo siguiente(List<Mensaje> conversacion, List<EsquemaHerramienta> herramientas)
            throws ErrorModelo;
}
