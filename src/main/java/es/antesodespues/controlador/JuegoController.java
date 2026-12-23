package es.antesodespues.controlador;

import es.antesodespues.modelo.Decision;
import es.antesodespues.modelo.DirectorDeRonda;
import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.modo.ModoJuego;
import es.antesodespues.modelo.servicio.Audio;
import es.antesodespues.modelo.servicio.FuenteMusica;
import es.antesodespues.modelo.servicio.Reproductor;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * CONTROLADOR (MVC). Recibe lo que hace el usuario, actualiza el modelo y le dice a la vista
 * qué mostrar. Solo depende de interfaces, ni siquiera de Swing: el hilo de la interfaz
 * le llega como un Executor. Lo lento (agente, internet) va en otro hilo.
 */
public class JuegoController {

    private final VistaJuego vista;
    private final List<ModoJuego> modos;
    private final DirectorDeRonda director;
    private final FuenteMusica musica;
    private final Reproductor reproductor;
    private final String infoAgente;
    private final Executor hiloInterfaz;
    private final ExecutorService segundoPlano = Executors.newSingleThreadExecutor(r -> {
        Thread hilo = new Thread(r, "segundo-plano");
        hilo.setDaemon(true);
        return hilo;
    });

    private Partida partida;
    private List<ModoJuego> modosPartida;
    private Decision decision;
    private Audio audio;
    /** La siguiente ronda, que se prepara mientras el jugador ve el resultado. */
    private CompletableFuture<Optional<Ronda>> proxima;
    private String titulo = "";

    private record Ronda(Decision decision, Audio audio) { }

    /** @param hiloInterfaz dónde ejecutar lo que toca la vista (en Swing, SwingUtilities::invokeLater) */
    public JuegoController(VistaJuego vista, List<ModoJuego> modos, DirectorDeRonda director,
                           FuenteMusica musica, Reproductor reproductor, String infoAgente,
                           Executor hiloInterfaz) {
        this.vista = vista;
        this.modos = List.copyOf(modos);
        this.director = director;
        this.musica = musica;
        this.reproductor = reproductor;
        this.infoAgente = infoAgente;
        this.hiloInterfaz = hiloInterfaz;
    }

    public void iniciar() {
        List<String> nombres = modos.stream().map(ModoJuego::nombre).toList();
        vista.alEmpezar(this::empezar);
        vista.alResponder(this::responder);
        vista.alPedirPista(this::pedirPista);
        vista.alRepetir(this::sonar);
        vista.alContinuar(this::continuar);
        vista.alSalir(this::salir);
        vista.mostrarMenu(nombres, List.of(Nivel.values()), infoAgente);
        vista.abrir();
    }

    private void empezar(String nombreModo, Nivel nivel) {
        modosPartida = modos.stream().filter(m -> m.nombre().equals(nombreModo)).toList();
        titulo = nombreModo + " · Nivel " + nivel.nombre();
        partida = new Partida(nivel);
        proxima = null;
        prepararRonda();
    }

    private void prepararRonda() {
        CompletableFuture<Optional<Ronda>> ronda = proxima != null ? proxima : pedirRonda();
        proxima = null;
        Partida p = partida;
        if (!ronda.isDone()) {
            vista.mostrarCargando(titulo, partida.vidas(), partida.racha(), partida.puntos());
        }
        ronda.thenAccept(r -> hiloInterfaz.execute(() -> {
            if (partida == p) { // se ignora si se ha salido al menú
                empezarRonda(r);
            }
        }));
    }

    /** El agente decide la ronda y se descarga el audio, en segundo plano. */
    private CompletableFuture<Optional<Ronda>> pedirRonda() {
        Partida p = partida;
        List<ModoJuego> m = modosPartida;
        return CompletableFuture.supplyAsync(() -> director.decidir(p, m)
                .map(d -> new Ronda(d, musica.audio(d.pregunta().cancion()).orElse(null))), segundoPlano)
                .exceptionally(e -> {
                    e.printStackTrace();
                    return Optional.empty();
                });
    }

    private void empezarRonda(Optional<Ronda> ronda) {
        if (ronda.isEmpty()) {
            partida.terminar();
            mostrarFinal();
        } else if (partida.presentar(ronda.get().decision().pregunta())) {
            decision = ronda.get().decision();
            audio = ronda.get().audio();
            vista.mostrarPregunta(decision.pregunta(), audio != null, partida.nivel().permitePistas());
            sonar();
        }
    }

    private void responder(int opcion) {
        if (!partida.responder(opcion)) {
            return; // el estado actual no permite responder
        }
        vista.mostrarResultado(decision.pregunta(), opcion, decision.motivo() + "\n" + decision.origen(),
                audio == null ? null : audio.portada(), partida.vidas(), partida.racha(), partida.puntos());
        if (partida.vidas() > 0) {
            proxima = pedirRonda(); // el agente piensa mientras el jugador lee el resultado
        }
    }

    private void pedirPista() {
        if (!partida.nivel().permitePistas()) {
            return;
        }
        Decision d = decision;
        int respondidas = partida.historial().total();
        enSegundoPlano(() -> director.pista(d.pregunta()), texto -> {
            // Si ya ha respondido, la pista llega tarde y no se muestra
            if (d == decision && partida.historial().total() == respondidas) {
                vista.mostrarMensaje(texto);
            }
        });
    }

    private void continuar() {
        if (!partida.continuar()) {
            return;
        }
        reproductor.parar();
        if (partida.terminada()) {
            mostrarFinal();
        } else {
            prepararRonda();
        }
    }

    private void salir() {
        reproductor.parar();
        if (partida != null) {
            partida.terminar();
        }
        partida = null;
        decision = null;
        proxima = null;
        vista.volverAlMenu();
    }

    private void sonar() {
        if (audio != null) {
            reproductor.reproducir(audio.mp3());
            vista.iniciarProgreso();
        }
    }

    private void mostrarFinal() {
        vista.mostrarFinal(partida.puntos(), partida.mejorRacha(), partida.historial());
    }

    /** Ejecuta la tarea en otro hilo y entrega el resultado en el hilo de la interfaz. */
    private <T> void enSegundoPlano(Supplier<T> tarea, Consumer<T> alTerminar) {
        Partida deEstaPartida = partida;
        segundoPlano.submit(() -> {
            try {
                T resultado = tarea.get();
                hiloInterfaz.execute(() -> {
                    if (partida == deEstaPartida) { // se ignora si se ha salido al menú
                        alTerminar.accept(resultado);
                    }
                });
            } catch (RuntimeException e) {
                e.printStackTrace();
            }
        });
    }
}
