package es.antesodespues.vista;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import java.awt.Font;

/** Tarjeta donde habla el presentador: pistas y por qué eligió cada canción. */
class TarjetaPresentador extends Tarjeta {

    private static final long serialVersionUID = 1L;
    private static final int ANCHO_TEXTO = 420;

    private final JLabel cabecera = Estilo.rotulo(" ", Estilo.ACENTO);
    private final JLabel cuerpo = Estilo.etiqueta(" ", Font.PLAIN, 15f, Estilo.TEXTO);
    private final JLabel pie = Estilo.etiqueta(" ", Font.PLAIN, 12.5f, Estilo.SUAVE);

    TarjetaPresentador() {
        super(14, 22);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(cabecera);
        add(Box.createVerticalStrut(6));
        add(cuerpo);
        add(Box.createVerticalStrut(4));
        add(pie);
        setVisible(false);
    }

    void mostrar(String titulo, String texto, String nota) {
        cabecera.setText(titulo.toUpperCase());
        cuerpo.setText(Estilo.parrafo(texto, ANCHO_TEXTO));
        pie.setText(nota.isBlank() ? " " : Estilo.parrafo(nota, ANCHO_TEXTO));
        setVisible(true);
        revalidate();
        repaint();
    }

    void ocultar() {
        setVisible(false);
    }
}
