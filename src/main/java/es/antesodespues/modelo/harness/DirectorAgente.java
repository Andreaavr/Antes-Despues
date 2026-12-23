package es.antesodespues.modelo.harness;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Decision;
import es.antesodespues.modelo.DirectorDeRonda;
import es.antesodespues.modelo.EstadoJugador;
import es.antesodespues.modelo.Pregunta;
import es.antesodespues.modelo.agente.Agente;
import es.antesodespues.modelo.agente.ResultadoAgente;
import es.antesodespues.modelo.agente.Tarea;
import es.antesodespues.modelo.harness.herramientas.BuscarCanciones;
import es.antesodespues.modelo.harness.herramientas.PresentarPregunta;
import es.antesodespues.modelo.harness.herramientas.ProponerPista;
import es.antesodespues.modelo.harness.sensores.CancionExiste;
import es.antesodespues.modelo.harness.sensores.CancionNoRepetida;
import es.antesodespues.modelo.harness.sensores.DificultadEnRango;
import es.antesodespues.modelo.harness.sensores.ModoPermitido;
import es.antesodespues.modelo.harness.sensores.MotivoJustificado;
import es.antesodespues.modelo.harness.sensores.PistaBreve;
import es.antesodespues.modelo.harness.sensores.PistaNoRevela;
import es.antesodespues.modelo.modo.ModoJuego;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * El HARNESS del juego. Monta cada tarea del agente con sus guías, sus herramientas
 * y sus sensores, y si el agente no termina bien, el juego sigue con el plan B.
 */
public class DirectorAgente implements DirectorDeRonda {

    public static final int PASOS_ELEGIR = 6;
    public static final int PASOS_PISTA = 3;

    private final Agente agente;
    private final Catalogo catalogo;
    private final DirectorDeRonda respaldo;
    private final Random azar;
    private final String guiaElegir = Guias.cargar("elegir-pregunta");
    private final String guiaPista = Guias.cargar("dar-pista");

    public DirectorAgente(Agente agente, Catalogo catalogo, DirectorDeRonda respaldo, Random azar) {
        this.agente = agente;
        this.catalogo = catalogo;
        this.respaldo = respaldo;
        this.azar = azar;
    }

    @Override
    public Optional<Decision> decidir(EstadoJugador jugador, List<ModoJuego> modos) {
        ContextoRonda contexto = new ContextoRonda(catalogo, jugador, modos);
        if (contexto.disponibles().isEmpty()) {
            return Optional.empty();
        }
        Tarea<Decision> tarea = new Tarea<>("elegir-pregunta", guiaElegir, objetivo(contexto),
                List.of(new BuscarCanciones(contexto, azar),
                        new PresentarPregunta(contexto, sensoresPregunta(contexto), azar)),
                PresentarPregunta.NOMBRE, PASOS_ELEGIR);
        ResultadoAgente<Decision> resultado = agente.ejecutar(tarea);
        if (resultado.valor().isPresent()) {
            return Optional.of(resultado.valor().get().conOrigen(origen(resultado)));
        }
        return respaldo.decidir(jugador, modos).map(d -> d.conOrigen(
                "Elegida por el plan B (reglas fijas) porque el agente " + resultado.fallo() + "."));
    }

    /** Al modelo solo se le dan el género y el país: no puede revelar lo que no sabe. */
    @Override
    public String pista(Pregunta pregunta) {
        Cancion c = pregunta.cancion();
        Tarea<String> tarea = new Tarea<>("dar-pista", guiaPista,
                "Datos de la canción: género " + c.genero() + "; país del artista: " + c.pais()
                        + ". Escribe la pista.",
                List.of(new ProponerPista(sensoresPista(c))), ProponerPista.NOMBRE, PASOS_PISTA);
        return agente.ejecutar(tarea).valor().orElseGet(() -> respaldo.pista(pregunta));
    }

    static List<Sensor<PropuestaPregunta>> sensoresPregunta(ContextoRonda contexto) {
        return List.of(new CancionExiste(contexto.catalogo()), new CancionNoRepetida(contexto),
                new ModoPermitido(contexto), new DificultadEnRango(contexto.jugador().nivel()), new MotivoJustificado());
    }

    static List<Sensor<String>> sensoresPista(Cancion cancion) {
        return List.of(new PistaNoRevela(cancion), new PistaBreve());
    }

    static String objetivo(ContextoRonda c) {
        return "Ronda " + (c.jugador().historial().total() + 1)
                + ". Modos permitidos: " + String.join(", ", c.nombresModos()) + ".\n"
                + "Historial del jugador:\n" + ResumenJugador.de(c) + "\n"
                + "Elige la siguiente pregunta para este jugador.";
    }

    private static String origen(ResultadoAgente<Decision> r) {
        String texto = "Elegida por el agente IA en " + r.pasos() + (r.pasos() == 1 ? " paso" : " pasos");
        if (r.rechazos() > 0) {
            texto += "; el harness le corrigió " + r.rechazos() + (r.rechazos() == 1 ? " vez" : " veces");
        }
        return texto + ".";
    }
}
