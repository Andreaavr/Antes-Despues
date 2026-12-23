package es.antesodespues.modelo.agente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * El agente: un modelo de lenguaje con herramientas, en un bucle
 * PENSAR (el modelo decide) -> ACTUAR (se ejecuta la herramienta) -> OBSERVAR (el resultado vuelve al modelo),
 * hasta que una herramienta entrega el resultado final o se agotan los pasos.
 * No sabe nada del juego: lo específico está en las herramientas y en el harness.
 */
public class Agente {

    private final Modelo modelo;
    private final Traza traza;

    public Agente(Modelo modelo, Traza traza) {
        this.modelo = modelo;
        this.traza = traza;
    }

    public <T> ResultadoAgente<T> ejecutar(Tarea<T> tarea) {
        List<Mensaje> conversacion = new ArrayList<>(List.of(
                Mensaje.sistema(tarea.sistema()), Mensaje.usuario(tarea.objetivo())));
        List<EsquemaHerramienta> esquemas = tarea.herramientas().stream().map(Herramienta::esquema).toList();
        traza.registrar(tarea.nombre(), 0, "objetivo", tarea.objetivo());
        int rechazos = 0;

        for (int paso = 1; paso <= tarea.maxPasos(); paso++) {
            RespuestaModelo respuesta;
            try {
                respuesta = modelo.siguiente(conversacion, esquemas);
            } catch (ErrorModelo e) {
                traza.registrar(tarea.nombre(), paso, "error", e.getMessage());
                return ResultadoAgente.fallo(paso, rechazos, "no ha podido usar el modelo (" + e.getMessage() + ")");
            }
            conversacion.add(Mensaje.asistente(respuesta.texto(), respuesta.llamadas()));

            if (respuesta.llamadas().isEmpty()) {
                rechazos++;
                traza.registrar(tarea.nombre(), paso, "rechazo", "Texto sin herramienta: " + respuesta.texto());
                conversacion.add(Mensaje.usuario("No has llamado a ninguna herramienta. "
                        + "Para terminar debes llamar a " + tarea.herramientaFinal() + "."));
                continue;
            }
            for (Llamada llamada : respuesta.llamadas()) {
                traza.registrar(tarea.nombre(), paso, "llamada", llamada.nombre() + " " + llamada.argumentos());
                ResultadoHerramienta<T> resultado = ejecutarHerramienta(tarea, llamada);
                traza.registrar(tarea.nombre(), paso, resultado.rechazo() ? "rechazo" : "observacion",
                        resultado.observacion());
                if (resultado.rechazo()) {
                    rechazos++;
                }
                if (resultado.valor().isPresent()) {
                    traza.registrar(tarea.nombre(), paso, "fin", "Terminado en " + paso + " pasos");
                    return ResultadoAgente.exito(resultado.valor().get(), paso, rechazos);
                }
                conversacion.add(Mensaje.resultado(llamada.nombre(), resultado.observacion()));
            }
        }
        traza.registrar(tarea.nombre(), tarea.maxPasos(), "fin", "Límite de pasos alcanzado");
        return ResultadoAgente.fallo(tarea.maxPasos(), rechazos,
                "no ha terminado en " + tarea.maxPasos() + " pasos");
    }

    private static <T> ResultadoHerramienta<T> ejecutarHerramienta(Tarea<T> tarea, Llamada llamada) {
        Optional<Herramienta<T>> herramienta = tarea.herramientas().stream()
                .filter(h -> h.esquema().nombre().equals(llamada.nombre()))
                .findFirst();
        if (herramienta.isEmpty()) {
            List<String> nombres = tarea.herramientas().stream().map(h -> h.esquema().nombre()).toList();
            return ResultadoHerramienta.rechazo("La herramienta «" + llamada.nombre()
                    + "» no existe. Herramientas disponibles: " + String.join(", ", nombres) + ".");
        }
        try {
            return herramienta.get().ejecutar(llamada.argumentos());
        } catch (RuntimeException e) {
            return ResultadoHerramienta.rechazo("Error al ejecutar " + llamada.nombre() + ": " + e.getMessage()
                    + ". Revisa los argumentos e inténtalo de nuevo.");
        }
    }
}
