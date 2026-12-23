package es.antesodespues.modelo.harness;

import es.antesodespues.apoyo.Datos;
import es.antesodespues.apoyo.ModeloGuionizado;
import es.antesodespues.apoyo.TrazaMemoria;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Decision;
import es.antesodespues.modelo.DirectorSimple;
import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.Pregunta;
import es.antesodespues.modelo.agente.Agente;
import es.antesodespues.modelo.agente.ErrorModelo;
import es.antesodespues.modelo.agente.Modelo;
import es.antesodespues.modelo.ia.ModeloSimulado;
import es.antesodespues.modelo.modo.ModoAnio;
import es.antesodespues.modelo.modo.ModoJuego;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static es.antesodespues.apoyo.ModeloGuionizado.llamada;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectorAgenteTest {

    private final Catalogo catalogo = Datos.catalogo();

    private DirectorAgente director(Modelo modelo) {
        Random azar = new Random(7);
        return new DirectorAgente(new Agente(modelo, new TrazaMemoria()), catalogo,
                new DirectorSimple(catalogo, azar), azar);
    }

    @Test
    void elAgenteCorrigeSuPropuestaYLaRondaUsaLaCorregida() { // A7
        ModeloGuionizado modelo = new ModeloGuionizado(
                llamada("presentar_pregunta", "id", 999, "modo", "Año", "dificultad", 2, "motivo", "Para probarte."),
                llamada("presentar_pregunta", "id", 2, "modo", "Año", "dificultad", 2,
                        "motivo", "Para probarte con los setenta."));
        Decision d = director(modelo).decidir(new Partida(), Datos.modos()).orElseThrow();
        assertEquals(2, d.pregunta().cancion().id());
        assertEquals("Año", d.pregunta().modo());
        assertTrue(d.origen().contains("agente IA") && d.origen().contains("corrigió 1 vez"), d.origen());
    }

    @Test
    void siElModeloFallaSigueElPlanB() { // A8
        Decision d = director(new ModeloGuionizado(new ErrorModelo("Ollama cerrado", null)))
                .decidir(new Partida(), Datos.modos()).orElseThrow();
        assertTrue(d.origen().contains("plan B"), d.origen());
        assertTrue(catalogo.canciones().contains(d.pregunta().cancion()));
        for (Nivel nivel : Nivel.values()) { // el plan B también respeta el nivel
            Decision b = director(new ModeloGuionizado(new ErrorModelo("x", null)))
                    .decidir(new Partida(nivel), Datos.modos()).orElseThrow();
            assertTrue(nivel.admite(b.pregunta().dificultad()), nivel + ": " + b.pregunta().dificultad());
        }
    }

    @Test
    void siNoTerminaEnSeisPasosSigueElPlanB() { // A8
        ModeloGuionizado modelo = new ModeloGuionizado(llamada("buscar_canciones"));
        Decision d = director(modelo).decidir(new Partida(), Datos.modos()).orElseThrow();
        assertEquals(DirectorAgente.PASOS_ELEGIR, modelo.recibidas().size());
        assertTrue(d.origen().contains("plan B"), d.origen());
    }

    @Test
    void elHistorialVaEnElObjetivo() { // A13
        ModeloGuionizado modelo = new ModeloGuionizado(new ErrorModelo("x", null));
        director(modelo).decidir(Datos.partidaCon(catalogo, 3), Datos.modos());
        String objetivo = modelo.recibidas().get(0).get(1).texto();
        assertTrue(objetivo.contains("1980: 0/1") && objetivo.contains("Vidas: 2")
                && objetivo.contains("Nivel: Media"), objetivo);
    }

    @Test
    void laPistaSoloRecibeGeneroYPais() { // A11
        ModeloGuionizado modelo = new ModeloGuionizado(llamada("proponer_pista", "texto", "Suena a rock británico."));
        Cancion c = catalogo.porId(1).orElseThrow();
        Pregunta p = new ModoAnio().crearPregunta(c, 1, catalogo, new Random(1));
        assertEquals("Suena a rock británico.", director(modelo).pista(p));
        String enviado = modelo.recibidas().get(0).toString();
        assertTrue(enviado.contains(c.genero()) && enviado.contains(c.pais()));
        assertFalse(enviado.contains(c.titulo()) || enviado.contains(c.artista())
                || enviado.contains(String.valueOf(c.anio())), "Al modelo le llegan datos de la respuesta");
    }

    @Test
    void unaPistaQueRevelaNuncaLlegaAlJugador() { // A6 A8
        ModeloGuionizado modelo = new ModeloGuionizado(llamada("proponer_pista", "texto", "Es de 1975."));
        Pregunta p = new ModoAnio().crearPregunta(catalogo.porId(1).orElseThrow(), 1, catalogo, new Random(1));
        String pista = director(modelo).pista(p);
        assertEquals(DirectorAgente.PASOS_PISTA, modelo.recibidas().size());
        assertFalse(pista.contains("1975"));
        assertTrue(pista.startsWith("Género"), "Debe usar la pista del plan B");
    }

    @Test
    void partidasCompletasConElModeloSimulado() { // A1 A2 A3 A4 A5
        List<ModoJuego> soloAnio = List.of(new ModoAnio());
        for (int semilla = 0; semilla < 150; semilla++) {
            Random azar = new Random(semilla);
            Nivel nivel = Nivel.values()[semilla % 3];
            DirectorAgente director = new DirectorAgente(new Agente(new ModeloSimulado(azar), new TrazaMemoria()),
                    catalogo, new DirectorSimple(catalogo, azar), azar);
            Partida partida = new Partida(nivel);
            while (!partida.terminada()) {
                var d = director.decidir(partida, soloAnio);
                if (d.isEmpty()) {
                    break;
                }
                Pregunta p = d.get().pregunta();
                assertFalse(partida.historial().usadas().contains(p.cancion()), "Canción repetida");
                assertEquals("Año", p.modo());
                assertTrue(nivel.admite(p.dificultad()), nivel + " con dificultad " + p.dificultad());
                assertTrue(d.get().motivo().length() >= 15);
                assertTrue(d.get().origen().contains("agente IA"), d.get().origen());
                partida.presentar(p);
                partida.responder(azar.nextInt(2));
                partida.continuar();
            }
        }
    }
}
