package es.antesodespues.vista;

import es.antesodespues.modelo.Historial.Marca;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import java.util.TreeMap;

/** Aciertos por década dibujados como las columnas de un ecualizador. */
class PerfilDecadas extends JComponent {

    private static final long serialVersionUID = 1L;
    private static final int ALTO_BARRA = 110;

    private transient Map<Integer, Marca> marcas = new TreeMap<>();

    PerfilDecadas() {
        setOpaque(false);
        setAlignmentX(0.5f);
    }

    void mostrar(Map<Integer, Marca> nuevas) {
        marcas = new TreeMap<>(nuevas);
        Dimension d = new Dimension(Math.max(200, marcas.size() * 72), ALTO_BARRA + 52);
        setPreferredSize(d);
        setMaximumSize(d);
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        int columna = 72;
        int ancho = 30;
        int inicio = (getWidth() - marcas.size() * columna) / 2;
        int base = 22 + ALTO_BARRA;
        int i = 0;
        for (Map.Entry<Integer, Marca> e : marcas.entrySet()) {
            int x = inicio + i * columna + (columna - ancho) / 2;
            Marca m = e.getValue();
            double proporcion = m.total() == 0 ? 0 : (double) m.aciertos() / m.total();
            g2.setColor(Estilo.BORDE);
            g2.fill(new RoundRectangle2D.Double(x, 22, ancho, ALTO_BARRA, 10, 10));
            double alto = Math.max(proporcion > 0 ? 10 : 0, ALTO_BARRA * proporcion);
            g2.setPaint(new GradientPaint(0, (float) (base - alto), Estilo.BIEN, 0, base,
                    Estilo.mezclar(Estilo.BIEN, Estilo.FONDO, 0.45)));
            g2.fill(new RoundRectangle2D.Double(x, base - alto, ancho, alto, 10, 10));
            centrado(g2, m.aciertos() + "/" + m.total(), x + ancho / 2, 14, Estilo.letra(Font.BOLD, 13f), Estilo.TEXTO);
            centrado(g2, "'" + String.format("%02d", e.getKey() % 100), x + ancho / 2, base + 22,
                    Estilo.letra(Font.BOLD, 14f), Estilo.SUAVE);
            i++;
        }
        g2.dispose();
    }

    private static void centrado(Graphics2D g2, String texto, int x, int y, Font letra, java.awt.Color color) {
        g2.setFont(letra);
        g2.setColor(color);
        FontMetrics m = g2.getFontMetrics();
        g2.drawString(texto, x - m.stringWidth(texto) / 2, y);
    }
}
