package es.antesodespues.modelo;

/**
 * La pregunta elegida para la ronda. El motivo y el origen se enseñan al jugador
 * después de responder.
 */
public record Decision(Pregunta pregunta, String motivo, String origen) {

    public Decision conOrigen(String nuevoOrigen) {
        return new Decision(pregunta, motivo, nuevoOrigen);
    }
}
