package es.antesodespues.vista;

import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;

/** Barras de ecualizador animadas: se ven mientras el agente piensa. */
class Ecualizador extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int BARRAS = 9;

    private final Timer reloj;
    private double tiempo;

    Ecualizador(int ancho, int alto) {
        Dimension d = new Dimension(ancho, alto);
        setPreferredSize(d);
        setMaximumSize(d);
        setOpaque(false);
        setAlignmentX(0.5f);
        reloj = new Timer(40, e -> {
            tiempo += 0.09;
            repaint();
        });
    }

    void animar(boolean activo) {
        if (activo) {
            reloj.start();
        } else {
            reloj.stop();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        double hueco = getWidth() / (BARRAS * 1.9);
        double ancho = hueco * 0.9;
        double inicio = (getWidth() - BARRAS * hueco * 1.9 + hueco) / 2;
        for (int i = 0; i < BARRAS; i++) {
            double fase = Math.sin(tiempo * (1.7 + i * 0.37) + i * 1.3) * 0.5
                    + Math.sin(tiempo * (2.9 - i * 0.21) + i) * 0.5;
            double alto = getHeight() * (0.18 + 0.82 * Math.abs(fase));
            double x = inicio + i * hueco * 1.9;
            double y = getHeight() - alto;
            g2.setPaint(new GradientPaint(0, (float) y, Estilo.DORADO, 0, getHeight(), Estilo.ACENTO));
            g2.fill(new RoundRectangle2D.Double(x, y, ancho, alto, ancho, ancho));
        }
        g2.dispose();
    }
}
