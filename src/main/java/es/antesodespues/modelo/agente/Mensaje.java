package es.antesodespues.modelo.agente;

import java.util.List;

/** Un mensaje de la conversación entre el agente y el modelo. */
public record Mensaje(Rol rol, String texto, List<Llamada> llamadas, String herramienta) {

    public enum Rol { SISTEMA, USUARIO, ASISTENTE, HERRAMIENTA }

    public static Mensaje sistema(String texto) {
        return new Mensaje(Rol.SISTEMA, texto, List.of(), null);
    }

    public static Mensaje usuario(String texto) {
        return new Mensaje(Rol.USUARIO, texto, List.of(), null);
    }

    public static Mensaje asistente(String texto, List<Llamada> llamadas) {
        return new Mensaje(Rol.ASISTENTE, texto, List.copyOf(llamadas), null);
    }

    /** La observación: lo que devolvió una herramienta. */
    public static Mensaje resultado(String herramienta, String texto) {
        return new Mensaje(Rol.HERRAMIENTA, texto, List.of(), herramienta);
    }
}
