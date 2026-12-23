package es.antesodespues.modelo;

import es.antesodespues.apoyo.Datos;
import es.antesodespues.modelo.modo.ModoAnio;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidaTest {

    private final Catalogo catalogo = Datos.catalogo();

    private Pregunta pregunta(int id) {
        return new ModoAnio().crearPregunta(catalogo.porId(id).orElseThrow(), 1, catalogo, new Random(id));
    }

    @Test
    void soloSePuedeResponderUnaVez() { // J1
        Partida partida = new Partida();
        assertFalse(partida.responder(0), "No se puede responder antes de que haya pregunta");
        assertTrue(partida.presentar(pregunta(1)));
        assertTrue(partida.responder(partida.pregunta().correcta()));
        assertFalse(partida.responder(partida.pregunta().correcta()), "La segunda respuesta debe ignorarse");
        assertEquals(1, partida.historial().total());
        assertEquals(1, partida.racha());
    }

    @Test
    void cadaNivelTieneSusVidasYPistas() { // J5 J6
        assertEquals(5, new Partida(Nivel.BAJA).vidas());
        assertEquals(3, new Partida(Nivel.MEDIA).vidas());
        assertEquals(2, new Partida(Nivel.ALTA).vidas());
        assertTrue(Nivel.BAJA.permitePistas() && Nivel.MEDIA.permitePistas());
        assertFalse(Nivel.ALTA.permitePistas(), "En nivel Alta no hay pistas");
    }

    @Test
    void terminaAlPerderLasTresVidas() { // J2
        Partida partida = Datos.partidaCon(catalogo, 1, 2);
        assertEquals(1, partida.vidas());
        assertFalse(partida.terminada());
        partida.presentar(pregunta(3));
        partida.responder(1 - partida.pregunta().correcta());
        partida.continuar();
        assertEquals(0, partida.vidas());
        assertTrue(partida.terminada());
        assertFalse(partida.presentar(pregunta(4)), "Una partida terminada no admite preguntas");
    }
}
