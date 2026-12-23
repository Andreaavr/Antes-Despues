package es.antesodespues.modelo.agente;

import java.util.List;

/**
 * Un encargo para el agente.
 * @param sistema guía permanente (prompt de sistema)
 * @param objetivo lo que hay que conseguir ahora
 * @param herramientaFinal la herramienta con la que se entrega el resultado
 * @param maxPasos límite de llamadas al modelo
 */
public record Tarea<T>(String nombre, String sistema, String objetivo,
                       List<Herramienta<T>> herramientas, String herramientaFinal, int maxPasos) {

    public Tarea {
        herramientas = List.copyOf(herramientas);
    }
}
