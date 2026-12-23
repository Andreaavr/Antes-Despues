package es.antesodespues.vista;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Barra fina de progreso del fragmento. */
class Barra extends JComponent {

    private static final long serialVersionUID = 1L;

    private double valor;

    Barra(int ancho) {
        Dimension d = new Dimension(ancho, 4);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setAlignmentX(0.5f);
    }

    void valor(double nuevo) {
        valor = Math.max(0, Math.min(1, nuevo));
        repaint();
    }

    double valor() {
        return valor;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        int h = getHeight();
        g2.setColor(Estilo.BORDE);
        g2.fillRoundRect(0, 0, getWidth(), h, h, h);
        g2.setColor(Estilo.ACENTO);
        g2.fillRoundRect(0, 0, (int) (getWidth() * valor), h, h, h);
        g2.dispose();
    }
}
