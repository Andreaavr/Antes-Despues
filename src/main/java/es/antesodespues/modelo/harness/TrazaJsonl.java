package es.antesodespues.modelo.harness;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.agente.Traza;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/** Guarda cada paso del agente como una línea JSON en trazas/sesion-<fecha>.jsonl. */
public class TrazaJsonl implements Traza {

    private final Path fichero;
    private boolean avisado;

    public TrazaJsonl(Path fichero) {
        this.fichero = fichero;
    }

    public static TrazaJsonl nuevaSesion(Path carpeta) {
        String nombre = "sesion-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        return new TrazaJsonl(carpeta.resolve(nombre + ".jsonl"));
    }

    @Override
    public synchronized void registrar(String tarea, int paso, String tipo, String detalle) {
        JsonObject linea = new JsonObject();
        linea.addProperty("hora", LocalTime.now().truncatedTo(ChronoUnit.MILLIS).toString());
        linea.addProperty("tarea", tarea);
        linea.addProperty("paso", paso);
        linea.addProperty("tipo", tipo);
        linea.addProperty("detalle", detalle);
        try {
            Files.createDirectories(fichero.toAbsolutePath().getParent());
            Files.writeString(fichero, linea + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            if (!avisado) {
                avisado = true;
                System.err.println("No se puede escribir la traza en " + fichero + ": " + e.getMessage());
            }
        }
    }

    public Path fichero() {
        return fichero;
    }
}
