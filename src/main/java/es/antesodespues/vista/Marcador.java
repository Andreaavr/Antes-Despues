package es.antesodespues.vista;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;

/** Barra superior de la partida: marca, modo y nivel, vidas, racha, puntos y botón de salir. */
class Marcador extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel titulo = Estilo.etiqueta("", Font.PLAIN, 14f, Estilo.SUAVE);
    private final Vidas vidas = new Vidas();
    private final JLabel racha = Estilo.etiqueta("", Font.BOLD, 14f, Estilo.TEXTO);
    private final JLabel puntos = Estilo.etiqueta("", Font.BOLD, 14f, Estilo.DORADO);
    private final JButton salir = Estilo.boton("Salir", Estilo.Tipo.SECUNDARIO, 13f);
    private int totalVidas;

    Marcador() {
        super(new BorderLayout(20, 0));
        setOpaque(false);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        derecha.setOpaque(false);
        derecha.add(vidas);
        derecha.add(racha);
        derecha.add(puntos);
        derecha.add(salir);
        add(Estilo.etiqueta("ANTES / DESPUÉS", Estilo.espaciada(Font.BOLD, 13f, 0.16f), Estilo.TEXTO), BorderLayout.WEST);
        add(titulo, BorderLayout.CENTER);
        add(derecha, BorderLayout.EAST);
    }

    void alSalir(Runnable accion) {
        salir.addActionListener(e -> accion.run());
    }

    void titulo(String texto) {
        titulo.setText(texto);
    }

    /** Las vidas vacías se dibujan respecto al máximo visto en la partida. */
    void actualizar(int vidasActuales, int rachaActual, int puntosActuales) {
        totalVidas = Math.max(totalVidas, vidasActuales);
        vidas.actualizar(vidasActuales, totalVidas);
        racha.setText("Racha " + rachaActual);
        puntos.setText(puntosActuales + " pts");
    }

    void reiniciar() {
        totalVidas = 0;
    }
}
