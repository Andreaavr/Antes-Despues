package es.antesodespues.modelo.agente;

import com.google.gson.JsonObject;

/** El modelo pide ejecutar una herramienta con unos argumentos. */
public record Llamada(String nombre, JsonObject argumentos) { }
