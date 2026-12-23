package es.antesodespues.arquitectura;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sensor de arquitectura: reglas que el compilador no comprueba. */
class ArquitecturaTest {

    private static final Path RAIZ = Path.of("src/main/java/es/antesodespues");

    private static List<String> violaciones(String carpeta, String... prohibidos) throws IOException {
        List<String> encontradas = new ArrayList<>();
        try (Stream<Path> ficheros = Files.walk(RAIZ.resolve(carpeta))) {
            for (Path f : ficheros.filter(p -> p.toString().endsWith(".java")).toList()) {
                for (String linea : Files.readAllLines(f, StandardCharsets.UTF_8)) {
                    for (String prohibido : prohibidos) {
                        if (linea.startsWith("import") && linea.contains(prohibido)) {
                            encontradas.add(RAIZ.relativize(f) + ": " + linea.trim());
                        }
                    }
                }
            }
        }
        return encontradas;
    }

    @Test
    void elModeloNoDependeDeLaVistaNiDelControlador() throws IOException { // M1
        List<String> v = violaciones("modelo", "es.antesodespues.vista", "es.antesodespues.controlador",
                "javax.swing", "java.awt");
        assertTrue(v.isEmpty(), "Mueve esta dependencia fuera del modelo: " + v);
    }

    @Test
    void laVistaNoUsaElAgenteNiLosServicios() throws IOException { // M2
        List<String> v = violaciones("vista", "modelo.agente", "modelo.harness", "modelo.ia", "modelo.servicio");
        assertTrue(v.isEmpty(), "La vista solo debe recibir datos del controlador: " + v);
    }

    @Test
    void elControladorNoDependeDeSwing() throws IOException { // M3
        List<String> v = violaciones("controlador", "javax.swing", "java.awt");
        assertTrue(v.isEmpty(), "Recibe el hilo de la interfaz como Executor en lugar de usar Swing: " + v);
    }

    @Test
    void soloLosEstadosCambianLaPartida() throws IOException { // M4
        List<String> v = new ArrayList<>();
        try (Stream<Path> ficheros = Files.walk(RAIZ)) {
            for (Path f : ficheros.filter(p -> p.toString().endsWith(".java")).toList()) {
                String ruta = RAIZ.relativize(f).toString().replace('\\', '/');
                if (ruta.startsWith("modelo/estado/") || ruta.equals("modelo/Partida.java")) {
                    continue;
                }
                String codigo = Files.readString(f, StandardCharsets.UTF_8);
                if (codigo.matches("(?s).*\\.(cambiarEstado|ponerPregunta|anotarRespuesta)\\(.*")) {
                    v.add(ruta);
                }
            }
        }
        assertTrue(v.isEmpty(), "Usa presentar, responder, continuar o terminar; "
                + "los cambios internos de la partida son cosa de sus estados: " + v);
    }

    @Test
    void elAgenteNoPuedeTocarLaPartida() throws IOException { // A10
        List<String> v = new ArrayList<>();
        for (String carpeta : List.of("modelo/agente", "modelo/harness", "modelo/ia")) {
            v.addAll(violaciones(carpeta, "es.antesodespues.modelo.Partida;", "es.antesodespues.modelo.estado"));
        }
        assertTrue(v.isEmpty(), "El agente solo puede recibir EstadoJugador (solo lectura): " + v);
    }
}
