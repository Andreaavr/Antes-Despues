package es.antesodespues.vista;

import es.antesodespues.modelo.Pregunta;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Pantalla de juego: compone el marcador, el vinilo, la pregunta, las respuestas y el presentador. */
class PanelJuego extends Fondo {

    private static final long serialVersionUID = 1L;
    private static final int SEGUNDOS = 30;

    private final Marcador marcador = new Marcador();
    private final Vinilo vinilo = new Vinilo(224);
    private final JLabel lineaTitulo = Estilo.etiqueta(" ", Font.BOLD, 19f, Estilo.TEXTO);
    private final JLabel lineaDetalle = Estilo.etiqueta(" ", Font.PLAIN, 14f, Estilo.SUAVE);
    private final Barra barra = new Barra(300);
    private final JLabel enunciado = Estilo.etiqueta(" ", Font.PLAIN, 18f, Estilo.SUAVE);
    private final JLabel destacado = Estilo.etiqueta(" ", Estilo.espaciada(Font.BOLD, 54f, -0.02f), Estilo.ACENTO);
    private final CardLayout zonas = new CardLayout();
    private final JPanel zona = new JPanel(zonas);
    private final JPanel opciones = new JPanel(new GridLayout(0, 2, 14, 12));
    private final Ecualizador ecualizador = new Ecualizador(150, 54);
    private final TarjetaPresentador presentador = new TarjetaPresentador();
    private final JButton pista = Estilo.boton("Pedir pista", Estilo.Tipo.SECUNDARIO, 14f);
    private final JButton repetir = Estilo.boton("Volver a escuchar", Estilo.Tipo.SECUNDARIO, 14f);
    private final JButton continuar = Estilo.boton("Continuar", Estilo.Tipo.PRIMARIO, 14f);

    private final transient List<JButton> botones = new ArrayList<>();
    private final Timer reloj;
    private transient IntConsumer alResponder = i -> { };

    PanelJuego() {
        super(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(16, 26, 22, 26));
        reloj = new Timer(100, e -> avanzar());
        add(marcador, BorderLayout.NORTH);
        add(centro(), BorderLayout.CENTER);
        JPanel abajo = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        abajo.setOpaque(false);
        abajo.add(pista);
        abajo.add(repetir);
        abajo.add(continuar);
        add(abajo, BorderLayout.SOUTH);
    }

    private JPanel centro() {
        opciones.setOpaque(false);
        JPanel conOpciones = new JPanel(new BorderLayout());
        conOpciones.setOpaque(false);
        conOpciones.add(opciones, BorderLayout.NORTH);

        JPanel pensando = new JPanel();
        pensando.setOpaque(false);
        pensando.setLayout(new BoxLayout(pensando, BoxLayout.Y_AXIS));
        pensando.add(ecualizador);
        pensando.add(Box.createVerticalStrut(12));
        pensando.add(Estilo.etiqueta("El agente está eligiendo canción…", Font.PLAIN, 15f, Estilo.SUAVE));

        zona.setOpaque(false);
        zona.add(conOpciones, "opciones");
        zona.add(pensando, "pensando");
        fijar(zona, 640, 124);

        JPanel hueco = new JPanel(new BorderLayout());
        hueco.setOpaque(false);
        hueco.add(presentador, BorderLayout.CENTER);
        fijar(hueco, 660, 124);

        JPanel columna = new JPanel();
        columna.setOpaque(false);
        columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
        for (JComponent c : List.of(vinilo, lineaTitulo, lineaDetalle, barra, enunciado, destacado, zona, hueco)) {
            columna.add(c);
            if (c == vinilo || c == lineaDetalle || c == barra || c == destacado || c == zona) {
                columna.add(Box.createVerticalStrut(c == barra ? 16 : 10));
            }
        }
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(columna);
        return centro;
    }

    private static void fijar(JComponent c, int ancho, int alto) {
        Dimension d = new Dimension(ancho, alto);
        c.setPreferredSize(d);
        c.setMinimumSize(d);
        c.setMaximumSize(d);
        c.setAlignmentX(0.5f);
    }

    // --- Avisos ---

    void alResponder(IntConsumer accion) {
        alResponder = accion;
    }

    void alPedirPista(Runnable accion) {
        pista.addActionListener(e -> {
            pista.setEnabled(false);
            presentador.mostrar("Pista", "El presentador está pensando…", "");
            accion.run();
        });
    }

    void alRepetir(Runnable accion) {
        repetir.addActionListener(e -> accion.run());
    }

    void alContinuar(Runnable accion) {
        continuar.addActionListener(e -> accion.run());
    }

    void alSalir(Runnable accion) {
        marcador.alSalir(accion);
    }

    // --- Estados de la pantalla ---

    void reiniciar() {
        marcador.reiniciar();
        pararProgreso();
        ecualizador.animar(false);
    }

    void cargando(String partida, int vidas, int racha, int puntos) {
        marcador.titulo(partida);
        marcador.actualizar(vidas, racha, puntos);
        pararProgreso();
        vinilo.ponerEtiqueta("?", Estilo.ACENTO);
        for (JLabel l : List.of(lineaTitulo, lineaDetalle, enunciado, destacado)) {
            l.setText(" ");
        }
        opciones.removeAll();
        botones.clear();
        zonas.show(zona, "pensando");
        ecualizador.animar(true);
        presentador.ocultar();
        pista.setVisible(false);
        repetir.setVisible(false);
        continuar.setVisible(false);
        revalidate();
        repaint();
    }

    void pregunta(Pregunta p, boolean hayAudio, boolean hayPistas) {
        ecualizador.animar(false);
        zonas.show(zona, "opciones");
        vinilo.ponerEtiqueta(hayAudio ? "?" : "SIN AUDIO", Estilo.ACENTO);
        vinilo.girar(hayAudio);
        // Sin audio se enseña el título para que se pueda seguir jugando
        boolean preguntaArtista = p.opciones().contains(p.cancion().artista());
        lineaTitulo.setText(hayAudio ? " " : "«" + p.cancion().titulo() + "»"
                + (preguntaArtista ? "" : ", de " + p.cancion().artista()));
        lineaDetalle.setText(hayAudio ? "Escucha el fragmento" : "No hay fragmento para esta canción");

        enunciado.setFont(Estilo.letra(Font.PLAIN, 18f));
        enunciado.setForeground(Estilo.SUAVE);
        enunciado.setText(p.enunciado());
        destacado.setText(p.destacado().isEmpty() ? " " : p.destacado());
        destacado.setVisible(!p.destacado().isEmpty());

        opciones.removeAll();
        botones.clear();
        for (int i = 0; i < p.opciones().size(); i++) {
            int indice = i;
            JButton b = Estilo.boton(conFlecha(p.opciones().get(i)), Estilo.Tipo.SECUNDARIO, 18f);
            b.setPreferredSize(new Dimension(300, 56));
            b.addActionListener(e -> alResponder.accept(indice));
            botones.add(b);
            opciones.add(b);
        }
        presentador.ocultar();
        pista.setEnabled(true);
        pista.setVisible(hayPistas);
        repetir.setVisible(hayAudio);
        revalidate();
        repaint();
    }

    private static String conFlecha(String opcion) {
        return switch (opcion) {
            case "Antes" -> "←   Antes";
            case "Después" -> "Después   →";
            default -> opcion;
        };
    }

    void resultado(Pregunta p, int elegida, String explicacion, byte[] portada, int vidas, int racha, int puntos) {
        marcador.actualizar(vidas, racha, puntos);
        if (portada != null) {
            vinilo.ponerPortada(portada);
        } else {
            vinilo.ponerEtiqueta(String.valueOf(p.cancion().anio()), Estilo.DORADO);
        }
        lineaTitulo.setText("«" + p.cancion().titulo() + "»");
        lineaDetalle.setText(p.cancion().artista() + "  ·  " + p.cancion().anio());
        boolean acierto = p.esCorrecta(elegida);
        enunciado.setFont(Estilo.espaciada(Font.BOLD, 24f, -0.01f));
        enunciado.setForeground(acierto ? Estilo.BIEN : Estilo.MAL);
        enunciado.setText(acierto ? "¡Acertaste!" : "Has fallado");
        marcarRespuestas(p, elegida);
        int salto = explicacion.indexOf('\n');
        presentador.mostrar("Por qué esta canción", salto < 0 ? explicacion : explicacion.substring(0, salto),
                salto < 0 ? "" : explicacion.substring(salto + 1));
        pista.setVisible(false);
        continuar.setText(vidas > 0 ? "Continuar" : "Ver resultado");
        continuar.setVisible(true);
        continuar.requestFocusInWindow();
        revalidate();
        repaint();
    }

    private void marcarRespuestas(Pregunta p, int elegida) {
        for (int i = 0; i < botones.size(); i++) {
            JButton b = botones.get(i);
            for (var oyente : b.getActionListeners()) {
                b.removeActionListener(oyente);
            }
            if (p.esCorrecta(i)) {
                Estilo.marcar(b, Estilo.BIEN, "✓");
            } else if (i == elegida) {
                Estilo.marcar(b, Estilo.MAL, "✗");
            }
        }
    }

    /** Pista que llega del controlador. */
    void mensaje(String texto) {
        presentador.mostrar("Pista del presentador", texto, "");
    }

    void iniciarProgreso() {
        barra.valor(0);
        reloj.restart();
        vinilo.girar(true);
    }

    void pararProgreso() {
        reloj.stop();
        barra.valor(0);
        vinilo.girar(false);
    }

    private void avanzar() {
        barra.valor(barra.valor() + 1.0 / (SEGUNDOS * 10));
        if (barra.valor() >= 1) {
            reloj.stop();
            vinilo.girar(false);
        }
    }
}
