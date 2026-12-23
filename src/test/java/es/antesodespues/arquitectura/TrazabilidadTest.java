package es.antesodespues.arquitectura;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sensor SDD: cada requisito de specs/agente.md tiene al menos un test que lo cita con // <id>. */
class TrazabilidadTest {

    @Test
    void cadaRequisitoTieneUnTest() throws IOException {
        String spec = Files.readString(Path.of("specs/agente.md"), StandardCharsets.UTF_8);
        List<String> requisitos = new ArrayList<>();
        Matcher m = Pattern.compile("\\*\\*([AJM]\\d+)\\*\\*").matcher(spec);
        while (m.find()) {
            requisitos.add(m.group(1));
        }
        assertTrue(!requisitos.isEmpty(), "La spec no tiene requisitos");

        StringBuilder tests = new StringBuilder();
        try (Stream<Path> ficheros = Files.walk(Path.of("src/test/java"))) {
            for (Path f : ficheros.filter(p -> p.toString().endsWith("Test.java")).toList()) {
                tests.append(Files.readString(f, StandardCharsets.UTF_8)).append('\n');
            }
        }
        List<String> sinTest = requisitos.stream()
                .filter(id -> !Pattern.compile("//[^\\n]*\\b" + id + "\\b").matcher(tests).find())
                .toList();
        assertTrue(sinTest.isEmpty(), "Requisitos sin test: " + sinTest
                + ". Escribe un test con un comentario // <id> para cada uno.");
    }
}
