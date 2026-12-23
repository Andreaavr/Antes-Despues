package es.antesodespues.controlador;

import es.antesodespues.modelo.Nivel;

import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

/** Lo que el usuario puede hacer en la vista. El controlador se suscribe a estos avisos. */
public interface EntradaVista {

    /** El jugador elige un modo y un nivel. */
    void alEmpezar(BiConsumer<String, Nivel> accion);

    void alResponder(IntConsumer accion);

    void alPedirPista(Runnable accion);

    void alRepetir(Runnable accion);

    void alContinuar(Runnable accion);

    void alSalir(Runnable accion);
}
