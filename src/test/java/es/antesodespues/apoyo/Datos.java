package es.antesodespues.apoyo;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.modo.ModoAnio;
import es.antesodespues.modelo.modo.ModoArtista;
import es.antesodespues.modelo.modo.ModoJuego;

import java.util.List;
import java.util.Random;

/** Datos de prueba. */
public final class Datos {

    private Datos() { }

    public static Catalogo catalogo() {
        List<Cancion> canciones = List.of(
                new Cancion(1, "Queen", "Bohemian Rhapsody", 1975, "Reino Unido", "rock"),
                new Cancion(2, "ABBA", "Dancing Queen", 1976, "Suecia", "pop"),
                new Cancion(3, "Mecano", "Hijo de la Luna", 1986, "España", "pop"),
                new Cancion(4, "Nirvana", "Smells Like Teen Spirit", 1991, "Estados Unidos", "grunge"),
                new Cancion(5, "Shakira", "Hips Don't Lie", 2006, "Colombia", "pop latino"),
                new Cancion(6, "Rosalía", "MALAMENTE", 2018, "España", "flamenco pop"));
        return () -> canciones;
    }

    public static List<ModoJuego> modos() {
        return List.of(new ModoAnio(), new ModoArtista());
    }

    /** Una partida en la que ya han salido las canciones indicadas (todas falladas). */
    public static Partida partidaCon(Catalogo catalogo, int... ids) {
        Partida partida = new Partida();
        for (int id : ids) {
            partida.presentar(new ModoAnio().crearPregunta(catalogo.porId(id).orElseThrow(), 1, catalogo, new Random(1)));
            int correcta = partida.pregunta().correcta();
            partida.responder(1 - correcta);
            partida.continuar();
        }
        return partida;
    }
}
