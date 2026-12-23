package es.antesodespues.apoyo;

import es.antesodespues.modelo.agente.Traza;

import java.util.ArrayList;
import java.util.List;

/** Traza que guarda las líneas en memoria para comprobarlas. */
public class TrazaMemoria implements Traza {

    public final List<String> lineas = new ArrayList<>();

    @Override
    public void registrar(String tarea, int paso, String tipo, String detalle) {
        lineas.add(tarea + "|" + paso + "|" + tipo + "|" + detalle);
    }

    public long contar(String tipo) {
        return lineas.stream().filter(l -> l.split("\\|")[2].equals(tipo)).count();
    }
}
