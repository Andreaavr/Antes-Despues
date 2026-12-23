package es.antesodespues.modelo.harness.herramientas;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Decision;
import es.antesodespues.modelo.Pregunta;
import es.antesodespues.modelo.agente.Argumentos;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Herramienta;
import es.antesodespues.modelo.agente.Parametros;
import es.antesodespues.modelo.agente.ResultadoHerramienta;
import es.antesodespues.modelo.harness.ContextoRonda;
import es.antesodespues.modelo.harness.PropuestaPregunta;
import es.antesodespues.modelo.harness.Sensor;
import es.antesodespues.modelo.modo.ModoJuego;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Puerta de salida del harness: la propuesta solo se acepta si pasa todos los sensores.
 * La pregunta (y su respuesta correcta) la crea el código del modo, no el modelo.
 */
public class PresentarPregunta implements Herramienta<Decision> {

    public static final String NOMBRE = "presentar_pregunta";

    private final ContextoRonda contexto;
    private final List<Sensor<PropuestaPregunta>> sensores;
    private final Random azar;

    public PresentarPregunta(ContextoRonda contexto, List<Sensor<PropuestaPregunta>> sensores, Random azar) {
        this.contexto = contexto;
        this.sensores = List.copyOf(sensores);
        this.azar = azar;
    }

    @Override
    public EsquemaHerramienta esquema() {
        return new EsquemaHerramienta(NOMBRE,
                "Entrega la pregunta de esta ronda. Termina la tarea si el harness la acepta.",
                Parametros.nuevos()
                        .entero("id", "Id de una canción devuelta por buscar_canciones.", true)
                        .opcion("modo", "Modo de juego.", contexto.nombresModos())
                        .entero("dificultad", "De 1 (fácil) a 5 (difícil), dentro del rango del nivel.", true)
                        .texto("motivo", "Una frase breve (máximo 150 caracteres) para el jugador: por qué eliges esta canción.", true)
                        .json());
    }

    @Override
    public ResultadoHerramienta<Decision> ejecutar(JsonObject argumentos) {
        Optional<Integer> id = Argumentos.entero(argumentos, "id");
        Optional<String> modo = Argumentos.texto(argumentos, "modo");
        Optional<Integer> dificultad = Argumentos.entero(argumentos, "dificultad");
        Optional<String> motivo = Argumentos.texto(argumentos, "motivo");
        List<String> faltan = new ArrayList<>();
        if (id.isEmpty()) faltan.add("id");
        if (modo.isEmpty()) faltan.add("modo");
        if (dificultad.isEmpty()) faltan.add("dificultad");
        if (motivo.isEmpty()) faltan.add("motivo");
        if (!faltan.isEmpty()) {
            return ResultadoHerramienta.rechazo("Faltan campos o tienen un formato incorrecto: "
                    + String.join(", ", faltan) + ". " + NOMBRE + " necesita id (entero), modo (texto), "
                    + "dificultad (entero del 1 al 5) y motivo (texto).");
        }

        PropuestaPregunta propuesta = new PropuestaPregunta(id.get(), modo.get(), dificultad.get(), motivo.get());
        List<String> errores = sensores.stream().map(s -> s.revisar(propuesta)).flatMap(Optional::stream).toList();
        if (!errores.isEmpty()) {
            return ResultadoHerramienta.rechazo("Propuesta rechazada por el harness:\n- "
                    + String.join("\n- ", errores) + "\nCorrígela y vuelve a llamar a " + NOMBRE + ".");
        }

        Cancion cancion = contexto.catalogo().porId(propuesta.id()).orElseThrow();
        ModoJuego elegido = contexto.modo(propuesta.modo()).orElseThrow();
        Pregunta pregunta = elegido.crearPregunta(cancion, propuesta.dificultad(), contexto.catalogo(), azar);
        return ResultadoHerramienta.fin(new Decision(pregunta, propuesta.motivo().trim(), ""), "Pregunta aceptada.");
    }
}
