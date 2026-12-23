package es.antesodespues.modelo.modo;

import es.antesodespues.apoyo.Datos;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.CatalogoCsv;
import es.antesodespues.modelo.Pregunta;
import org.junit.jupiter.api.Test;

import java.time.Year;
import java.util.HashSet;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModosTest {

    @Test
    void anioDeReferenciaValidoYRespuestaCoherente() { // J3
        Catalogo catalogo = CatalogoCsv.cargar();
        for (Cancion c : catalogo.canciones()) {
            for (int dificultad = 1; dificultad <= ModoJuego.DIFICULTAD_MAXIMA; dificultad++) {
                for (int semilla = 0; semilla < 10; semilla++) {
                    Pregunta p = new ModoAnio().crearPregunta(c, dificultad, catalogo, new Random(semilla));
                    int referencia = Integer.parseInt(p.destacado());
                    assertTrue(referencia != c.anio(), "Referencia igual al año real en " + c.titulo());
                    assertTrue(referencia <= Year.now().getValue(), "Referencia en el futuro: " + referencia);
                    boolean despues = c.anio() > referencia;
                    assertEquals(despues ? "Después" : "Antes", p.opciones().get(p.correcta()));
                }
            }
        }
    }

    @Test
    void cuatroArtistasDistintosYUnoCorrecto() { // J4
        Catalogo catalogo = Datos.catalogo();
        for (Cancion c : catalogo.canciones()) {
            for (int dificultad = 1; dificultad <= ModoJuego.DIFICULTAD_MAXIMA; dificultad++) {
                Pregunta p = new ModoArtista().crearPregunta(c, dificultad, catalogo, new Random(dificultad));
                assertEquals(4, new HashSet<>(p.opciones()).size());
                assertEquals(c.artista(), p.opciones().get(p.correcta()));
            }
        }
    }
}
