package es.antesodespues.modelo.harness;

import es.antesodespues.modelo.Historial;
import es.antesodespues.modelo.Historial.Marca;

import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

/**
 * Resumen de cómo va el jugador. Va dentro del objetivo de cada ronda (ingeniería de contexto):
 * así el modelo no gasta una llamada en pedirlo.
 */
final class ResumenJugador {

    private ResumenJugador() { }

    static String de(ContextoRonda contexto) {
        Historial h = contexto.jugador().historial();
        StringBuilder s = new StringBuilder()
                .append("Rondas jugadas: ").append(h.total()).append(" (aciertos: ").append(h.aciertos())
                .append("). Vidas: ").append(contexto.jugador().vidas())
                .append(". Racha: ").append(contexto.jugador().racha())
                .append(". Nivel: ").append(contexto.jugador().nivel().describir()).append(".\n");
        if (h.total() > 0) {
            s.append("Por década (aciertos/total): ").append(marcas(h.porDecada())).append('\n')
             .append("Por modo (aciertos/total): ").append(marcas(h.porModo())).append('\n');
        }
        Set<Integer> sinProbar = new TreeSet<>(contexto.decadasDisponibles());
        sinProbar.removeAll(h.porDecada().keySet());
        return s.append("Décadas aún sin probar: ").append(sinProbar.isEmpty() ? "ninguna" : sinProbar).append('.')
                .toString();
    }

    private static <K> String marcas(Map<K, Marca> marcas) {
        return marcas.entrySet().stream()
                .map(e -> e.getKey() + ": " + e.getValue().aciertos() + "/" + e.getValue().total())
                .collect(Collectors.joining(" · "));
    }
}
