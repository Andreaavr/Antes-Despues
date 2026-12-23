package es.antesodespues.modelo.harness;

/** Lo que propone el agente con presentar_pregunta, antes de que lo revisen los sensores. */
public record PropuestaPregunta(int id, String modo, int dificultad, String motivo) { }
