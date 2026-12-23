package es.antesodespues.modelo.agente;

import com.google.gson.JsonObject;

/** Algo que el agente puede hacer. T es el tipo del resultado final de la tarea. */
public interface Herramienta<T> {

    EsquemaHerramienta esquema();

    ResultadoHerramienta<T> ejecutar(JsonObject argumentos);
}
