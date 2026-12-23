package es.antesodespues.modelo;

/**
 * Lo que se puede consultar de una partida sin modificarla.
 * Es lo único que recibe el agente: así no puede corregir respuestas ni tocar puntos.
 */
public interface EstadoJugador {

    Historial historial();

    int vidas();

    int racha();

    /** El nivel elegido: limita la dificultad que puede usar el agente. */
    Nivel nivel();
}
