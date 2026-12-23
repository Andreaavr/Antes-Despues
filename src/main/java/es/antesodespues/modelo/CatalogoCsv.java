package es.antesodespues.modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/** Catálogo leído de canciones.csv. El id de cada canción es su número de línea. */
public final class CatalogoCsv implements Catalogo {

    private final List<Cancion> canciones;

    private CatalogoCsv(List<Cancion> canciones) {
        this.canciones = List.copyOf(canciones);
    }

    public static CatalogoCsv cargar() {
        InputStream entrada = CatalogoCsv.class.getResourceAsStream("/canciones.csv");
        if (entrada == null) {
            throw new IllegalStateException("No se encuentra canciones.csv");
        }
        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            List<Cancion> leidas = new ArrayList<>();
            lector.readLine(); // cabecera
            String linea;
            while ((linea = lector.readLine()) != null) {
                if (!linea.isBlank()) {
                    leidas.add(leerLinea(leidas.size() + 1, linea));
                }
            }
            return new CatalogoCsv(leidas);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static Cancion leerLinea(int id, String linea) {
        String[] c = linea.split(";");
        if (c.length != 5) {
            throw new IllegalArgumentException("Línea mal escrita en canciones.csv: " + linea);
        }
        return new Cancion(id, c[0].trim(), c[1].trim(), Integer.parseInt(c[2].trim()),
                c[3].trim(), c[4].trim());
    }

    @Override
    public List<Cancion> canciones() {
        return canciones;
    }
}
