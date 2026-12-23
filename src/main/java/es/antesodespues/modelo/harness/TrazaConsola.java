package es.antesodespues.modelo.harness;

import es.antesodespues.modelo.agente.Traza;

/** Muestra cada paso del agente en la terminal, resumido. */
public class TrazaConsola implements Traza {

    private static final int LARGO = 170;

    @Override
    public void registrar(String tarea, int paso, String tipo, String detalle) {
        String texto = detalle.replace('\n', ' ');
        if (texto.length() > LARGO) {
            texto = texto.substring(0, LARGO) + "…";
        }
        System.out.printf("[%s · paso %d] %-11s %s%n", tarea, paso, tipo, texto);
    }
}
