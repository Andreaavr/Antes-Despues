package es.antesodespues.vista;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** Panel con esquinas redondeadas y borde fino. */
class Tarjeta extends JPanel {

    private static final long serialVersionUID = 1L;

    Tarjeta(int margenVertical, int margenHorizontal) {
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(margenVertical, margenHorizontal, margenVertical, margenHorizontal));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        g2.setColor(Estilo.TARJETA);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.setColor(Estilo.BORDE);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.dispose();
    }
}
