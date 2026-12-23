package es.antesodespues.vista;

import es.antesodespues.controlador.VistaJuego;
import es.antesodespues.modelo.Historial;
import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.Pregunta;

import javax.swing.JFrame;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

/**
 * VISTA (MVC). Muestra lo que le dice el controlador y le avisa de los clics.
 * No contiene ninguna regla del juego.
 */
public class VentanaPrincipal implements VistaJuego {

    private final JFrame ventana = new JFrame("¿Antes o Después?");
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final PanelMenu menu = new PanelMenu();
    private final PanelJuego juego = new PanelJuego();
    private final PanelFinal fin = new PanelFinal();

    public VentanaPrincipal() {
        contenido.add(menu, "menu");
        contenido.add(juego, "juego");
        contenido.add(fin, "final");
        ventana.setContentPane(contenido);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setMinimumSize(new Dimension(880, 780));
        ventana.setSize(920, 820);
        ventana.setLocationRelativeTo(null);
    }

    /** Para hacer capturas en las pruebas. */
    public JPanel contenido() {
        return contenido;
    }

    @Override public void alEmpezar(BiConsumer<String, Nivel> accion) { menu.alElegir(accion); }
    @Override public void alResponder(IntConsumer accion) { juego.alResponder(accion); }
    @Override public void alPedirPista(Runnable accion) { juego.alPedirPista(accion); }
    @Override public void alRepetir(Runnable accion) { juego.alRepetir(accion); }
    @Override public void alContinuar(Runnable accion) { juego.alContinuar(accion); }

    @Override
    public void alSalir(Runnable accion) {
        juego.alSalir(accion);
        fin.alVolver(accion);
    }

    @Override
    public void abrir() {
        ventana.setVisible(true);
    }

    @Override
    public void mostrarMenu(List<String> modos, List<Nivel> niveles, String infoAgente) {
        menu.ponerModos(modos, niveles, infoAgente);
        volverAlMenu();
    }

    @Override
    public void volverAlMenu() {
        juego.reiniciar();
        fin.detener();
        menu.activo(true);
        tarjetas.show(contenido, "menu");
    }

    @Override
    public void mostrarCargando(String partida, int vidas, int racha, int puntos) {
        menu.activo(false);
        juego.cargando(partida, vidas, racha, puntos);
        tarjetas.show(contenido, "juego");
    }

    @Override
    public void mostrarPregunta(Pregunta pregunta, boolean hayAudio, boolean hayPistas) {
        juego.pregunta(pregunta, hayAudio, hayPistas);
    }

    @Override
    public void mostrarResultado(Pregunta pregunta, int elegida, String explicacion, byte[] portada,
                                 int vidas, int racha, int puntos) {
        juego.resultado(pregunta, elegida, explicacion, portada, vidas, racha, puntos);
    }

    @Override
    public void mostrarMensaje(String texto) {
        juego.mensaje(texto);
    }

    @Override
    public void iniciarProgreso() {
        juego.iniciarProgreso();
    }

    @Override
    public void mostrarFinal(int puntos, int mejorRacha, Historial historial) {
        juego.reiniciar();
        fin.mostrar(puntos, mejorRacha, historial);
        tarjetas.show(contenido, "final");
    }
}
