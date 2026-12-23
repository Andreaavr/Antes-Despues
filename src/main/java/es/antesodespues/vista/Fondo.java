package es.antesodespues.vista;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.geom.Ellipse2D;

/** Fondo común: degradado oscuro con los surcos de un disco gigante asomando por una esquina. */
class Fondo extends JPanel {

    private static final long serialVersionUID = 1L;

    Fondo(LayoutManager layout) {
        super(layout);
        setOpaque(true);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, Estilo.FONDO_ALTO, 0, h, Estilo.FONDO));
        g2.fillRect(0, 0, w, h);
        double cx = w * 1.02;
        double cy = h * 1.05;
        g2.setStroke(new BasicStroke(1f));
        for (double r = 60; r < Math.max(w, h) * 0.75; r += 7) {
            g2.setColor(new Color(255, 255, 255, r % 21 < 7 ? 9 : 5));
            g2.draw(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        }
        g2.dispose();
    }
}
