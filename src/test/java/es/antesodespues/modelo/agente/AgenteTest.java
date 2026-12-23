package es.antesodespues.modelo.agente;

import com.google.gson.JsonObject;
import es.antesodespues.apoyo.ModeloGuionizado;
import es.antesodespues.apoyo.TrazaMemoria;
import org.junit.jupiter.api.Test;

import java.util.List;

import static es.antesodespues.apoyo.ModeloGuionizado.llamada;
import static es.antesodespues.apoyo.ModeloGuionizado.texto;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AgenteTest {

    /** Herramienta final que solo acepta el valor "bien". */
    private static final Herramienta<String> ENTREGAR = new Herramienta<>() {
        @Override
        public EsquemaHerramienta esquema() {
            return new EsquemaHerramienta("entregar", "Entrega el valor", Parametros.nuevos()
                    .texto("valor", "valor", true).json());
        }

        @Override
        public ResultadoHerramienta<String> ejecutar(JsonObject argumentos) {
            String valor = Argumentos.texto(argumentos, "valor").orElse("");
            return valor.equals("bien") ? ResultadoHerramienta.fin(valor, "Aceptado")
                    : ResultadoHerramienta.rechazo("Valor incorrecto: envía «bien».");
        }
    };

    private static final Herramienta<String> MIRAR = new Herramienta<>() {
        @Override
        public EsquemaHerramienta esquema() {
            return new EsquemaHerramienta("mirar", "Observa", Parametros.nuevos().json());
        }

        @Override
        public ResultadoHerramienta<String> ejecutar(JsonObject argumentos) {
            return ResultadoHerramienta.observacion("Todo en orden.");
        }
    };

    private static Tarea<String> tarea(int maxPasos) {
        return new Tarea<>("prueba", "Guía", "Objetivo", List.of(MIRAR, ENTREGAR), "entregar", maxPasos);
    }

    private static String ultimoMensaje(ModeloGuionizado modelo, int llamada) {
        List<Mensaje> conversacion = modelo.recibidas().get(llamada);
        return conversacion.get(conversacion.size() - 1).texto();
    }

    @Test
    void reintentaTrasUnRechazoConLaExplicacion() { // A7
        ModeloGuionizado modelo = new ModeloGuionizado(llamada("entregar", "valor", "mal"),
                llamada("entregar", "valor", "bien"));
        ResultadoAgente<String> r = new Agente(modelo, new TrazaMemoria()).ejecutar(tarea(6));
        assertEquals("bien", r.valor().orElseThrow());
        assertEquals(2, r.pasos());
        assertEquals(1, r.rechazos());
        assertTrue(ultimoMensaje(modelo, 1).contains("envía «bien»"), "El modelo debe recibir cómo corregir");
    }

    @Test
    void avisaSiNoUsaHerramientasOUsaUnaQueNoExiste() { // A7
        ModeloGuionizado modelo = new ModeloGuionizado(texto("Creo que ya está."),
                llamada("inventada"), llamada("entregar", "valor", "bien"));
        ResultadoAgente<String> r = new Agente(modelo, new TrazaMemoria()).ejecutar(tarea(6));
        assertTrue(r.valor().isPresent());
        assertEquals(2, r.rechazos());
        assertTrue(ultimoMensaje(modelo, 1).contains("debes llamar a entregar"));
        assertTrue(ultimoMensaje(modelo, 2).contains("Herramientas disponibles: mirar, entregar"));
    }

    @Test
    void paraAlAlcanzarElLimiteDePasos() { // A8
        ModeloGuionizado modelo = new ModeloGuionizado(llamada("mirar"));
        ResultadoAgente<String> r = new Agente(modelo, new TrazaMemoria()).ejecutar(tarea(3));
        assertFalse(r.valor().isPresent());
        assertEquals(3, modelo.recibidas().size());
        assertTrue(r.fallo().contains("3 pasos"));
    }

    @Test
    void paraSiElModeloFalla() { // A8
        ModeloGuionizado modelo = new ModeloGuionizado(new ErrorModelo("sin conexión", null));
        ResultadoAgente<String> r = new Agente(modelo, new TrazaMemoria()).ejecutar(tarea(6));
        assertFalse(r.valor().isPresent());
        assertTrue(r.fallo().contains("sin conexión"));
    }

    @Test
    void registraCadaPasoEnLaTraza() { // A9
        TrazaMemoria traza = new TrazaMemoria();
        new Agente(new ModeloGuionizado(llamada("mirar"), llamada("entregar", "valor", "mal"),
                llamada("entregar", "valor", "bien")), traza).ejecutar(tarea(6));
        assertEquals(1L, traza.contar("objetivo"));
        assertEquals(3L, traza.contar("llamada"));
        assertEquals(2L, traza.contar("observacion")); // mirar y la entrega aceptada
        assertEquals(1L, traza.contar("rechazo"));
        assertEquals(1L, traza.contar("fin"));
    }
}
