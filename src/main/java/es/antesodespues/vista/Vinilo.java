package es.antesodespues.vista;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;

/** Un disco de vinilo dibujado a mano. Gira mientras suena y su etiqueta puede ser la portada. */
class Vinilo extends JComponent {

    private static final long serialVersionUID = 1L;
    /** 33 revoluciones por minuto, a unos 30 fotogramas por segundo. */
    private static final double GRADOS_POR_FOTOGRAMA = 33.3 * 360 / 60 / 30;

    private final Timer giro;
    private transient BufferedImage portada;
    private String texto = "";
    private Color colorEtiqueta = Estilo.ACENTO;
    private double angulo;
    private double velocidad = 1;

    Vinilo(int tamano) {
        Dimension d = new Dimension(tamano, tamano);
        setPreferredSize(d);
        setMinimumSize(d);
        setMaximumSize(d);
        setOpaque(false);
        setAlignmentX(0.5f);
        giro = new Timer(33, e -> {
            angulo = (angulo + GRADOS_POR_FOTOGRAMA * velocidad) % 360;
            repaint();
        });
    }

    void girar(boolean activo) {
        girar(activo, 1);
    }

    void girar(boolean activo, double velocidadRelativa) {
        velocidad = velocidadRelativa;
        if (activo) {
            giro.start();
        } else {
            giro.stop();
        }
    }

    void ponerPortada(byte[] datos) {
        portada = leer(datos);
        texto = portada == null ? "" : texto;
        repaint();
    }

    void ponerEtiqueta(String nuevoTexto, Color color) {
        portada = null;
        texto = nuevoTexto;
        colorEtiqueta = color;
        repaint();
    }

    private static BufferedImage leer(byte[] datos) {
        if (datos == null) {
            return null;
        }
        try {
            return ImageIO.read(new ByteArrayInputStream(datos));
        } catch (IOException e) {
            return null;
        }
    }

    private static Shape circulo(double cx, double cy, double r) {
        return new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = Estilo.suave(g.create());
        double d = Math.min(getWidth(), getHeight()) - 10;
        double r = d / 2;
        double cx = getWidth() / 2.0;
        double cy = getHeight() / 2.0 - 2;
        double rEtiqueta = r * 0.36;

        g2.setColor(new Color(0, 0, 0, 110));
        g2.fill(circulo(cx + 2, cy + 6, r));
        g2.setPaint(new RadialGradientPaint(new Point2D.Double(cx, cy), (float) r, new float[] {0f, 0.6f, 1f},
                new Color[] {new Color(0x26292F), new Color(0x131519), new Color(0x08090B)}));
        g2.fill(circulo(cx, cy, r));

        g2.setStroke(new BasicStroke(0.7f));
        for (double rr = rEtiqueta + 7; rr < r - 3; rr += 2.4) {
            int alfa = (int) (9 + 7 * Math.sin(rr * 0.45));
            g2.setColor(new Color(255, 255, 255, Math.max(3, alfa)));
            g2.draw(circulo(cx, cy, rr));
        }

        // Reflejos de la luz: no giran, como en un disco de verdad
        g2.setClip(circulo(cx, cy, r));
        g2.setPaint(new GradientPaint((float) (cx - r * 0.7), (float) (cy - r * 0.7), new Color(255, 255, 255, 46),
                (float) cx, (float) cy, new Color(255, 255, 255, 0)));
        g2.fill(new Arc2D.Double(cx - r, cy - r, d, d, 105, 38, Arc2D.PIE));
        g2.setPaint(new GradientPaint((float) (cx + r * 0.7), (float) (cy + r * 0.7), new Color(255, 255, 255, 34),
                (float) cx, (float) cy, new Color(255, 255, 255, 0)));
        g2.fill(new Arc2D.Double(cx - r, cy - r, d, d, 285, 38, Arc2D.PIE));
        g2.setClip(null);
        g2.setColor(new Color(255, 255, 255, 28));
        g2.draw(circulo(cx, cy, r - 0.5));

        AffineTransform original = g2.getTransform();
        g2.rotate(Math.toRadians(angulo), cx, cy);
        Shape etiqueta = circulo(cx, cy, rEtiqueta);
        if (portada != null) {
            g2.setClip(etiqueta);
            g2.drawImage(portada, (int) (cx - rEtiqueta), (int) (cy - rEtiqueta),
                    (int) (2 * rEtiqueta), (int) (2 * rEtiqueta), null);
            g2.setClip(null);
        } else {
            g2.setPaint(new RadialGradientPaint(new Point2D.Double(cx - rEtiqueta * 0.3, cy - rEtiqueta * 0.3),
                    (float) (rEtiqueta * 1.4), new float[] {0f, 1f},
                    new Color[] {Estilo.mezclar(colorEtiqueta, Color.WHITE, 0.18), colorEtiqueta.darker()}));
            g2.fill(etiqueta);
            g2.setColor(new Color(0, 0, 0, 45));
            g2.draw(circulo(cx, cy, rEtiqueta * 0.78));
            pintarTexto(g2, cx, cy, rEtiqueta);
        }
        g2.setTransform(original);
        g2.setColor(new Color(0, 0, 0, 70));
        g2.draw(circulo(cx, cy, rEtiqueta));
        g2.setColor(new Color(0x08090B));
        g2.fill(circulo(cx, cy, Math.max(3, r * 0.03)));
        g2.dispose();
    }

    private void pintarTexto(Graphics2D g2, double cx, double cy, double rEtiqueta) {
        if (texto.isEmpty()) {
            return;
        }
        // La letra más grande que quepa en el 75 % del diámetro de la etiqueta
        float tamano = (float) (rEtiqueta * 0.8);
        FontMetrics m;
        do {
            g2.setFont(Estilo.espaciada(Font.BOLD, tamano, 0.04f));
            m = g2.getFontMetrics();
            tamano -= 0.5f;
        } while (m.stringWidth(texto) > rEtiqueta * 1.5 && tamano > 6);
        g2.setColor(Estilo.TINTA);
        // Por encima del agujero central, como el texto de una etiqueta real
        g2.drawString(texto, (float) (cx - m.stringWidth(texto) / 2.0), (float) (cy - rEtiqueta * 0.14));
    }
}
