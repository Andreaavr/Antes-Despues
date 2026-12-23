package es.antesodespues.vista;

import es.antesodespues.modelo.Historial;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;

/** Pantalla final: disco de oro, plata o bronce, puntos y perfil por décadas. */
class PanelFinal extends Fondo {

    private static final long serialVersionUID = 1L;
    private static final Color PLATA = new Color(0xC9CED6);
    private static final Color BRONCE = new Color(0xC7865A);

    private final Vinilo vinilo = new Vinilo(168);
    private final JLabel disco = Estilo.etiqueta(" ", Estilo.espaciada(Font.BOLD, 13f, 0.18f), Estilo.DORADO);
    private final JLabel puntuacion = Estilo.etiqueta(" ", Estilo.espaciada(Font.BOLD, 60f, -0.02f), Estilo.TEXTO);
    private final JLabel resumen = Estilo.etiqueta(" ", Font.PLAIN, 16f, Estilo.SUAVE);
    private final PerfilDecadas perfil = new PerfilDecadas();
    private final JButton volver = Estilo.boton("Volver al menú", Estilo.Tipo.PRIMARIO, 16f);

    PanelFinal() {
        super(new GridBagLayout());
        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        columna.add(Estilo.rotulo("Fin de la partida", Estilo.SUAVE));
        columna.add(Box.createVerticalStrut(14));
        columna.add(vinilo);
        columna.add(Box.createVerticalStrut(8));
        columna.add(disco);
        columna.add(Box.createVerticalStrut(4));
        columna.add(puntuacion);
        columna.add(resumen);
        columna.add(Box.createVerticalStrut(26));
        columna.add(Estilo.rotulo("Tu perfil por décadas", Estilo.ACENTO));
        columna.add(Box.createVerticalStrut(6));
        columna.add(perfil);
        columna.add(Box.createVerticalStrut(22));
        columna.add(volver);
        add(columna);
    }

    void alVolver(Runnable accion) {
        volver.addActionListener(e -> accion.run());
    }

    void mostrar(int puntos, int mejorRacha, Historial historial) {
        double precision = historial.total() == 0 ? 0 : (double) historial.aciertos() / historial.total();
        String premio;
        Color color;
        if (historial.total() == 0) {
            premio = "Sin disco";
            color = Estilo.BORDE;
        } else if (precision >= 0.8) {
            premio = "Oro";
            color = Estilo.DORADO;
        } else if (precision >= 0.5) {
            premio = "Plata";
            color = PLATA;
        } else {
            premio = "Bronce";
            color = BRONCE;
        }
        vinilo.ponerEtiqueta(premio.toUpperCase(), color);
        vinilo.girar(true, 0.4);
        disco.setText(("Disco de " + premio.toLowerCase()).toUpperCase());
        disco.setForeground(color);
        puntuacion.setText(puntos + " pts");
        resumen.setText(historial.aciertos() + (historial.aciertos() == 1 ? " acierto de " : " aciertos de ") + historial.total() + "   ·   Mejor racha: " + mejorRacha);
        perfil.mostrar(historial.porDecada());
        revalidate();
        repaint();
    }

    void detener() {
        vinilo.girar(false);
    }
}
