package es.antesodespues.modelo.harness.herramientas;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Decision;
import es.antesodespues.modelo.Texto;
import es.antesodespues.modelo.agente.Argumentos;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Herramienta;
import es.antesodespues.modelo.agente.Parametros;
import es.antesodespues.modelo.agente.ResultadoHerramienta;
import es.antesodespues.modelo.harness.ContextoRonda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Herramienta de solo lectura: canciones que aún no han salido.
 * Da la década y el género, nunca el año exacto: el agente no lo necesita para decidir.
 */
public class BuscarCanciones implements Herramienta<Decision> {

    public static final String NOMBRE = "buscar_canciones";
    static final int LIMITE = 8;

    private final ContextoRonda contexto;
    private final Random azar;

    public BuscarCanciones(ContextoRonda contexto, Random azar) {
        this.contexto = contexto;
        this.azar = azar;
    }

    @Override
    public EsquemaHerramienta esquema() {
        return new EsquemaHerramienta(NOMBRE,
                "Lista hasta " + LIMITE + " canciones que aún no han salido en la partida. "
                        + "Se puede filtrar por década (por ejemplo 1980) y por género.",
                Parametros.nuevos()
                        .entero("decada", "Década, por ejemplo 1980. Opcional.", false)
                        .texto("genero", "Parte del nombre del género, por ejemplo rock. Opcional.", false)
                        .json());
    }

    @Override
    public ResultadoHerramienta<Decision> ejecutar(JsonObject argumentos) {
        Optional<Integer> decada = Argumentos.entero(argumentos, "decada");
        Optional<String> genero = Argumentos.texto(argumentos, "genero").map(Texto::normalizar);
        List<Cancion> encontradas = new ArrayList<>(contexto.disponibles().stream()
                .filter(c -> decada.isEmpty() || c.decada() == decada.get())
                .filter(c -> genero.isEmpty() || Texto.normalizar(c.genero()).contains(genero.get()))
                .toList());
        if (encontradas.isEmpty()) {
            return ResultadoHerramienta.observacion("No quedan canciones con ese filtro. "
                    + "Décadas con canciones disponibles: " + contexto.decadasDisponibles()
                    + ". Prueba con otro filtro o sin filtros.");
        }
        Collections.shuffle(encontradas, azar);
        StringBuilder s = new StringBuilder("Canciones disponibles (" + Math.min(LIMITE, encontradas.size())
                + " de " + encontradas.size() + "):");
        encontradas.stream().limit(LIMITE).forEach(c -> s.append("\nid=").append(c.id())
                .append(" | ").append(c.artista()).append(" – ").append(c.titulo())
                .append(" | década ").append(c.decada()).append(" | ").append(c.genero()));
        return ResultadoHerramienta.observacion(s.toString());
    }
}
