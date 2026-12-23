package es.antesodespues.modelo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Function;

/**
 * Memoria de la partida. Fuera del paquete modelo es de solo lectura:
 * solo Partida puede anotar respuestas.
 */
public class Historial {

    public record Respuesta(Pregunta pregunta, boolean acertada) { }

    public record Marca(int aciertos, int total) {
        public int fallos() {
            return total - aciertos;
        }
    }

    private final List<Respuesta> respuestas = new ArrayList<>();

    void anotar(Pregunta pregunta, boolean acertada) {
        respuestas.add(new Respuesta(pregunta, acertada));
    }

    public Map<Integer, Marca> porDecada() {
        return agrupar(r -> r.pregunta().cancion().decada());
    }

    public Map<String, Marca> porModo() {
        return agrupar(r -> r.pregunta().modo());
    }

    private <K extends Comparable<K>> Map<K, Marca> agrupar(Function<Respuesta, K> clave) {
        Map<K, Marca> marcas = new TreeMap<>();
        for (Respuesta r : respuestas) {
            marcas.merge(clave.apply(r), new Marca(r.acertada() ? 1 : 0, 1),
                    (a, b) -> new Marca(a.aciertos() + b.aciertos(), a.total() + b.total()));
        }
        return marcas;
    }

    public Set<Cancion> usadas() {
        Set<Cancion> usadas = new HashSet<>();
        respuestas.forEach(r -> usadas.add(r.pregunta().cancion()));
        return usadas;
    }

    public int total() {
        return respuestas.size();
    }

    public int aciertos() {
        return (int) respuestas.stream().filter(Respuesta::acertada).count();
    }
}
