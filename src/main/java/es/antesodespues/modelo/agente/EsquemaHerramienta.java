package es.antesodespues.modelo.agente;

import com.google.gson.JsonObject;

/** Descripción de una herramienta para el modelo: nombre, para qué sirve y sus parámetros. */
public record EsquemaHerramienta(String nombre, String descripcion, JsonObject parametros) { }
