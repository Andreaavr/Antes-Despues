package es.antesodespues.modelo.agente;

/** Registro de lo que hace el agente, paso a paso. */
@FunctionalInterface
public interface Traza {

    void registrar(String tarea, int paso, String tipo, String detalle);

    static Traza ambas(Traza a, Traza b) {
        return (tarea, paso, tipo, detalle) -> {
            a.registrar(tarea, paso, tipo, detalle);
            b.registrar(tarea, paso, tipo, detalle);
        };
    }
}
