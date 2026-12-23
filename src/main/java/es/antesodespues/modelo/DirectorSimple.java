package es.antesodespues.modelo;

import es.antesodespues.modelo.Historial.Marca;
import es.antesodespues.modelo.modo.ModoJuego;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.TreeMap;

/**
 * Plan B: decide con reglas fijas, sin IA. Se usa cuando el agente falla
 * y sirve de alternativa simple con la que comparar al agente.
 */
public class DirectorSimple implements DirectorDeRonda {

    private static final int RONDAS_DE_EXPLORACION = 3;

    private final Catalogo catalogo;
    private final Random azar;

    public DirectorSimple(Catalogo catalogo, Random azar) {
        this.catalogo = catalogo;
        this.azar = azar;
    }

    @Override
    public Optional<Decision> decidir(EstadoJugador jugador, List<ModoJuego> modos) {
        Historial historial = jugador.historial();
        Map<Integer, List<Cancion>> disponibles = disponiblesPorDecada(historial);
        if (disponibles.isEmpty()) {
            return Optional.empty();
        }
        Map<Integer, Marca> marcas = historial.porDecada();
        int decada = elegirDecada(disponibles, marcas, historial.total());
        List<Cancion> opciones = disponibles.get(decada);
        Cancion cancion = opciones.get(azar.nextInt(opciones.size()));
        ModoJuego modo = elegirModo(historial, modos);
        int dificultad = elegirDificultad(jugador);
        return Optional.of(new Decision(modo.crearPregunta(cancion, dificultad, catalogo, azar),
                explicar(decada, marcas.get(decada)), "Elegida por reglas fijas."));
    }

    @Override
    public String pista(Pregunta pregunta) {
        return "Género: " + pregunta.cancion().genero()
                + ". Origen del artista: " + pregunta.cancion().pais() + ".";
    }

    private Map<Integer, List<Cancion>> disponiblesPorDecada(Historial historial) {
        var usadas = historial.usadas();
        Map<Integer, List<Cancion>> grupos = new TreeMap<>();
        for (Cancion c : catalogo.canciones()) {
            if (!usadas.contains(c)) {
                grupos.computeIfAbsent(c.decada(), d -> new ArrayList<>()).add(c);
            }
        }
        return grupos;
    }

    /** Primero explora décadas nuevas; después sortea con más papeletas para las que más falla. */
    private int elegirDecada(Map<Integer, List<Cancion>> disponibles, Map<Integer, Marca> marcas, int rondas) {
        List<Integer> decadas = new ArrayList<>(disponibles.keySet());
        if (rondas < RONDAS_DE_EXPLORACION) {
            List<Integer> nuevas = decadas.stream().filter(d -> !marcas.containsKey(d)).toList();
            if (!nuevas.isEmpty()) {
                return nuevas.get(azar.nextInt(nuevas.size()));
            }
        }
        return sortear(decadas, d -> peso(marcas.get(d)));
    }

    private ModoJuego elegirModo(Historial historial, List<ModoJuego> modos) {
        Map<String, Marca> marcas = historial.porModo();
        return sortear(modos, m -> peso(marcas.get(m.nombre())));
    }

    private <T> T sortear(List<T> opciones, java.util.function.ToDoubleFunction<T> peso) {
        double sorteo = azar.nextDouble() * opciones.stream().mapToDouble(peso).sum();
        for (T opcion : opciones) {
            sorteo -= peso.applyAsDouble(opcion);
            if (sorteo < 0) {
                return opcion;
            }
        }
        return opciones.get(opciones.size() - 1);
    }

    /** Tasa de fallo estimada, al cuadrado para que lo débil destaque. */
    private static double peso(Marca marca) {
        double tasa = marca == null ? 0.5 : (marca.fallos() + 1.0) / (marca.total() + 2.0);
        return tasa * tasa;
    }

    private static int elegirDificultad(EstadoJugador jugador) {
        Nivel nivel = jugador.nivel();
        int extra = jugador.racha() / 2 - (jugador.vidas() == 1 ? 1 : 0);
        return nivel.ajustar(nivel.dificultadMinima() + extra);
    }

    private static String explicar(int decada, Marca marca) {
        String nombre = Texto.nombreDecada(decada);
        if (marca == null) {
            return "Aún no te había probado con " + nombre + ".";
        }
        if (marca.fallos() > marca.aciertos()) {
            return "Insisto con " + nombre + " porque se te resisten.";
        }
        return "Quería ver si mantienes el nivel en " + nombre + ".";
    }
}
