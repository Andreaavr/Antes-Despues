package es.antesodespues.vista;

import es.antesodespues.modelo.Nivel;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/** Pantalla inicial: elegir modo de juego y nivel. */
class PanelMenu extends Fondo {

    private static final long serialVersionUID = 1L;
    private static final Map<String, String> DESCRIPCION = Map.of(
            "Año", "¿Salió antes o después de un año?",
            "Artista", "¿Quién canta la canción que suena?");

    private final JPanel columna = new JPanel();
    private final Vinilo vinilo = new Vinilo(176);
    private transient BiConsumer<String, Nivel> alElegir = (m, n) -> { };

    PanelMenu() {
        super(new GridBagLayout());
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        vinilo.ponerEtiqueta("A/D", Estilo.ACENTO);
        add(columna);
    }

    void alElegir(BiConsumer<String, Nivel> accion) {
        alElegir = accion;
    }

    void activo(boolean activo) {
        vinilo.girar(activo, 0.4);
    }

    void ponerModos(List<String> modos, List<Nivel> niveles, String infoAgente) {
        columna.removeAll();
        columna.add(cabecera());
        columna.add(Box.createVerticalStrut(38));
        JPanel tarjetas = new JPanel(new GridLayout(1, modos.size(), 18, 0));
        tarjetas.setOpaque(false);
        modos.forEach(m -> tarjetas.add(tarjeta(m, niveles)));
        tarjetas.setAlignmentX(0.5f);
        columna.add(tarjetas);
        columna.add(Box.createVerticalStrut(30));
        columna.add(Estilo.etiqueta(infoAgente + "   ·   Audio y portadas: Deezer", Font.PLAIN, 12f, Estilo.SUAVE));
        revalidate();
        repaint();
    }

    private JPanel cabecera() {
        JPanel texto = new JPanel();
        texto.setOpaque(false);
        texto.setLayout(new BoxLayout(texto, BoxLayout.Y_AXIS));
        texto.add(izquierda(Estilo.rotulo("Juego musical · Con agente de IA", Estilo.ACENTO)));
        texto.add(Box.createVerticalStrut(8));
        texto.add(izquierda(Estilo.etiqueta("¿Antes o", Estilo.espaciada(Font.BOLD, 50f, -0.02f), Estilo.TEXTO)));
        texto.add(izquierda(Estilo.etiqueta("Después?", Estilo.espaciada(Font.BOLD, 50f, -0.02f), Estilo.TEXTO)));
        texto.add(Box.createVerticalStrut(10));
        texto.add(izquierda(Estilo.etiqueta("Escucha 30 segundos. Un agente aprende de tus fallos.",
                Font.PLAIN, 16f, Estilo.SUAVE)));

        JPanel fila = new JPanel();
        fila.setOpaque(false);
        fila.setLayout(new BoxLayout(fila, BoxLayout.X_AXIS));
        fila.add(vinilo);
        fila.add(Box.createHorizontalStrut(30));
        fila.add(texto);
        fila.setAlignmentX(0.5f);
        return fila;
    }

    private JPanel tarjeta(String modo, List<Nivel> niveles) {
        Tarjeta tarjeta = new Tarjeta(20, 24);
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.add(izquierda(Estilo.rotulo("Modo", Estilo.SUAVE)));
        tarjeta.add(Box.createVerticalStrut(4));
        tarjeta.add(izquierda(Estilo.etiqueta(modo, Estilo.espaciada(Font.BOLD, 28f, -0.01f), Estilo.TEXTO)));
        tarjeta.add(Box.createVerticalStrut(2));
        tarjeta.add(izquierda(Estilo.etiqueta(DESCRIPCION.getOrDefault(modo, " "), Font.PLAIN, 14f, Estilo.SUAVE)));
        tarjeta.add(Box.createVerticalStrut(18));

        JPanel botones = new JPanel(new GridLayout(1, niveles.size(), 8, 0));
        JPanel notas = new JPanel(new GridLayout(1, niveles.size(), 8, 0));
        for (Nivel nivel : niveles) {
            JButton b = Estilo.boton(nivel.nombre(), Estilo.Tipo.SECUNDARIO, 15f);
            b.setToolTipText("Dificultad " + nivel.dificultadMinima() + "–" + nivel.dificultadMaxima());
            b.addActionListener(e -> alElegir.accept(modo, nivel));
            botones.add(b);
            String nota = nivel.vidas() + " vidas" + (nivel.permitePistas() ? "" : ", sin pistas");
            notas.add(Estilo.etiqueta(nota, Font.PLAIN, 11f, Estilo.SUAVE));
        }
        for (JPanel p : List.of(botones, notas)) {
            p.setOpaque(false);
            tarjeta.add(izquierda(p));
            tarjeta.add(Box.createVerticalStrut(8));
        }
        tarjeta.setPreferredSize(new Dimension(392, 200));
        return tarjeta;
    }

    private static <T extends JComponent> T izquierda(T c) {
        c.setAlignmentX(0f);
        if (c instanceof JLabel l) {
            l.setHorizontalAlignment(SwingConstants.LEFT);
        }
        return c;
    }
}
