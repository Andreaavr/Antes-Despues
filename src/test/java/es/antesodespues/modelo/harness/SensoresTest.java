package es.antesodespues.modelo.harness;

import es.antesodespues.apoyo.Datos;
import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.Nivel;
import es.antesodespues.modelo.Partida;
import es.antesodespues.modelo.harness.sensores.CancionExiste;
import es.antesodespues.modelo.harness.sensores.CancionNoRepetida;
import es.antesodespues.modelo.harness.sensores.DificultadEnRango;
import es.antesodespues.modelo.harness.sensores.ModoPermitido;
import es.antesodespues.modelo.harness.sensores.MotivoJustificado;
import es.antesodespues.modelo.harness.sensores.PistaBreve;
import es.antesodespues.modelo.harness.sensores.PistaNoRevela;
import es.antesodespues.modelo.modo.ModoAnio;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SensoresTest {

    private final Catalogo catalogo = Datos.catalogo();

    private static PropuestaPregunta propuesta(int id, String modo, int dificultad, String motivo) {
        return new PropuestaPregunta(id, modo, dificultad, motivo);
    }

    private static PropuestaPregunta propuesta(int id) {
        return propuesta(id, "Año", 2, "Para probarte con los setenta.");
    }

    @Test
    void rechazaCancionesQueNoExisten() { // A1
        CancionExiste sensor = new CancionExiste(catalogo);
        assertTrue(sensor.revisar(propuesta(999)).orElseThrow().contains("buscar_canciones"),
                "El error debe decir cómo corregirlo");
        assertTrue(sensor.revisar(propuesta(1)).isEmpty());
    }

    @Test
    void rechazaCancionesRepetidas() { // A2
        Partida partida = Datos.partidaCon(catalogo, 1);
        CancionNoRepetida sensor = new CancionNoRepetida(new ContextoRonda(catalogo, partida, Datos.modos()));
        assertTrue(sensor.revisar(propuesta(1)).isPresent());
        assertTrue(sensor.revisar(propuesta(2)).isEmpty());
    }

    @Test
    void soloModosPermitidos() { // A3
        ContextoRonda soloAnio = new ContextoRonda(catalogo, new Partida(), List.of(new ModoAnio()));
        ModoPermitido sensor = new ModoPermitido(soloAnio);
        assertTrue(sensor.revisar(propuesta(1, "Artista", 2, "Motivo suficientemente largo")).isPresent());
        assertTrue(sensor.revisar(propuesta(1, "ano", 2, "Motivo suficientemente largo")).isEmpty(),
                "Debe aceptar el modo sin tilde ni mayúscula");
    }

    @Test
    void dificultadDentroDelNivel() { // A4
        int[][] validas = {{1, 2}, {2, 3, 4}, {4, 5}};
        Nivel[] niveles = {Nivel.BAJA, Nivel.MEDIA, Nivel.ALTA};
        for (int n = 0; n < niveles.length; n++) {
            DificultadEnRango sensor = new DificultadEnRango(niveles[n]);
            for (int d = 0; d <= 7; d++) {
                int dificultad = d;
                int nn = n;
                boolean valida = java.util.Arrays.stream(validas[n]).anyMatch(v -> v == dificultad);
                var error = sensor.revisar(propuesta(1, "Año", d, "Motivo suficientemente largo"));
                assertTrue(error.isEmpty() == valida, niveles[n] + " con dificultad " + d);
                error.ifPresent(e -> assertTrue(e.contains("nivel " + niveles[nn].nombre()), e));
            }
        }
    }

    @Test
    void exigeUnMotivo() { // A5
        MotivoJustificado sensor = new MotivoJustificado();
        assertTrue(sensor.revisar(propuesta(1, "Año", 2, "Porque sí")).isPresent());
        assertTrue(sensor.revisar(propuesta(1, "Año", 2, "Fallas mucho en los setenta.")).isEmpty());
        assertTrue(sensor.revisar(propuesta(1, "Año", 2, "Muy largo. ".repeat(16))).orElseThrow().contains("Resúmelo"),
                "Un motivo de más de 150 caracteres no cabe en pantalla");
    }

    @Test
    void pistasQueNoRevelanNada() { // A6
        Cancion cancion = catalogo.porId(1).orElseThrow();
        PistaNoRevela sensor = new PistaNoRevela(cancion);
        assertTrue(sensor.revisar("Salió en 1975").isPresent(), "Números");
        assertTrue(sensor.revisar("Es una rapsodia bohemian rhapsody").isPresent(), "Título");
        assertTrue(sensor.revisar("La canta QUEEN").isPresent(), "Artista");
        assertTrue(sensor.revisar("Un clásico del rock británico con ópera incluida.").isEmpty());
        String larga = "palabra ".repeat(31);
        assertTrue(new PistaBreve().revisar(larga).isPresent(), "Más de 30 palabras");
        assertTrue(new PistaBreve().revisar("Suena a rock.").isEmpty());
    }
}
