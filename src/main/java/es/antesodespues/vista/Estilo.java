package es.antesodespues.vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.TextAttribute;
import java.util.Map;

/** Identidad visual: colores de estudio de grabación, etiqueta naranja de vinilo y tipografía espaciada. */
final class Estilo {

    static final Color FONDO = new Color(0x0F1115);
    static final Color FONDO_ALTO = new Color(0x181C23);
    static final Color TARJETA = new Color(0x1B2028);
    static final Color BORDE = new Color(0x2C333E);
    static final Color TEXTO = new Color(0xF4EEE3);
    static final Color SUAVE = new Color(0x8E97A4);
    static final Color ACENTO = new Color(0xFF6B3D);
    static final Color DORADO = new Color(0xF2B84B);
    static final Color BIEN = new Color(0x34D399);
    static final Color MAL = new Color(0xF25C6B);
    static final Color TINTA = new Color(0x1A100B);

    enum Tipo { PRIMARIO, SECUNDARIO }

    private Estilo() { }

    static Font letra(int estilo, float tamano) {
        return new Font(Font.SANS_SERIF, estilo, 1).deriveFont(tamano);
    }

    /** Letra con espaciado entre caracteres: positivo para rótulos, negativo para titulares. */
    static Font espaciada(int estilo, float tamano, float espacio) {
        return letra(estilo, tamano).deriveFont(Map.of(TextAttribute.TRACKING, espacio));
    }

    static JLabel etiqueta(String texto, Font letra, Color color) {
        JLabel l = new JLabel(texto, SwingConstants.CENTER);
        l.setFont(letra);
        l.setForeground(color);
        l.setAlignmentX(0.5f);
        return l;
    }

    static JLabel etiqueta(String texto, int estilo, float tamano, Color color) {
        return etiqueta(texto, letra(estilo, tamano), color);
    }

    /** Rótulo pequeño en mayúsculas, como los de una mesa de mezclas. */
    static JLabel rotulo(String texto, Color color) {
        return etiqueta(texto.toUpperCase(), espaciada(Font.BOLD, 11f, 0.18f), color);
    }

    /** Texto centrado que salta de línea. Escapa el HTML porque puede venir de la IA. */
    static String parrafo(String texto, int ancho) {
        String seguro = texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
        return "<html><div style='text-align:center;width:" + ancho + "px'>" + seguro + "</div></html>";
    }

    static Graphics2D suave(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        return g2;
    }

    static Color mezclar(Color a, Color b, double t) {
        return new Color((int) (a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) (a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) (a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    static JButton boton(String texto, Tipo tipo, float tamano) {
        JButton b = new JButton(texto) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suave(g.create());
                boolean encima = isEnabled() && getModel().isRollover();
                int arco = 14;
                g2.setColor(encima ? mezclar(getBackground(), Color.WHITE, 0.07) : getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
                Color borde = (Color) getClientProperty("borde");
                if (borde != null || isFocusOwner()) {
                    g2.setStroke(new BasicStroke(1.3f));
                    g2.setColor(encima || isFocusOwner() ? ACENTO : borde);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arco, arco);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        if (tipo == Tipo.PRIMARIO) {
            b.setBackground(ACENTO);
            b.setForeground(TINTA);
        } else {
            b.setBackground(TARJETA);
            b.setForeground(TEXTO);
            b.putClientProperty("borde", BORDE);
        }
        b.setFont(letra(Font.BOLD, tamano));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(0.5f);
        return b;
    }

    /** Pinta un botón de respuesta como correcto o fallado. */
    static void marcar(JButton b, Color fondo, String simbolo) {
        b.setBackground(fondo);
        b.setForeground(TINTA);
        b.putClientProperty("borde", null);
        b.setText(simbolo + "  " + b.getText().replace("←", "").replace("→", "").trim());
        b.repaint();
    }
}
