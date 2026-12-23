package es.antesodespues.vista;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

/** Las vidas como discos pequeños: llenos los que quedan, vacíos los perdidos. */
class Vidas extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int DISCO = 16;
    private static final int HUECO = 6;

    private int quedan;
    private int total;

    Vidas() {
        setOpaque(false);
        actualizar(0, 0);
    }

    void actualizar(int nuevasQuedan, int nuevoTotal) {
        quedan = nuevasQuedan;
        total = nuevoTotal;
        Dimension d = new Dimension(Math.max(1, total * (DISCO + HUECO)), DISCO + 4);
        setPreferredSize(d);
        setMinimumSize(d);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        for (int i = 0; i < total; i++) {
            double x = i * (DISCO + HUECO);
            double y = (getHeight() - DISCO) / 2.0;
            if (i < quedan) {
                g2.setColor(new Color(0x0B0C0E));
                g2.fill(new Ellipse2D.Double(x, y, DISCO, DISCO));
                g2.setColor(new Color(255, 255, 255, 45));
                g2.draw(new Ellipse2D.Double(x + 2.5, y + 2.5, DISCO - 5, DISCO - 5));
                g2.setColor(Estilo.ACENTO);
                g2.fill(new Ellipse2D.Double(x + DISCO * 0.32, y + DISCO * 0.32, DISCO * 0.36, DISCO * 0.36));
            } else {
                g2.setStroke(new BasicStroke(1.2f));
                g2.setColor(Estilo.BORDE);
                g2.draw(new Ellipse2D.Double(x + 0.6, y + 0.6, DISCO - 1.2, DISCO - 1.2));
            }
        }
        g2.dispose();
    }
}
