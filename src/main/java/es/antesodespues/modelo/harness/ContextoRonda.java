package es.antesodespues.modelo.harness;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.EstadoJugador;
import es.antesodespues.modelo.Texto;
import es.antesodespues.modelo.modo.ModoJuego;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

/** Lo que el harness deja ver al agente en una ronda. El jugador es de solo lectura. */
public record ContextoRonda(Catalogo catalogo, EstadoJugador jugador, List<ModoJuego> modos) {

    public ContextoRonda {
        modos = List.copyOf(modos);
    }

    /** Busca un modo sin distinguir mayúsculas ni tildes ("ano" encuentra "Año"). */
    public Optional<ModoJuego> modo(String nombre) {
        return modos.stream()
                .filter(m -> Texto.normalizar(m.nombre()).equals(Texto.normalizar(nombre)))
                .findFirst();
    }

    public List<String> nombresModos() {
        return modos.stream().map(ModoJuego::nombre).toList();
    }

    public List<Cancion> disponibles() {
        Set<Cancion> usadas = jugador.historial().usadas();
        return catalogo.canciones().stream().filter(c -> !usadas.contains(c)).toList();
    }

    public Set<Integer> decadasDisponibles() {
        Set<Integer> decadas = new TreeSet<>();
        disponibles().forEach(c -> decadas.add(c.decada()));
        return decadas;
    }
}
