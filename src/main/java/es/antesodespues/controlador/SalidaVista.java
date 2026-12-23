package es.antesodespues.controlador;

import es.antesodespues.modelo.Historial;
import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.Pregunta;

import java.util.List;

/** Lo que el controlador puede pedir que se muestre. */
public interface SalidaVista {

    void abrir();

    void mostrarMenu(List<String> modos, List<Nivel> niveles, String infoAgente);

    void volverAlMenu();

    void mostrarCargando(String partida, int vidas, int racha, int puntos);

    void mostrarPregunta(Pregunta pregunta, boolean hayAudio, boolean hayPistas);

    void mostrarResultado(Pregunta pregunta, int elegida, String explicacion, byte[] portada,
                          int vidas, int racha, int puntos);

    void mostrarMensaje(String texto);

    void iniciarProgreso();

    void mostrarFinal(int puntos, int mejorRacha, Historial historial);
}
