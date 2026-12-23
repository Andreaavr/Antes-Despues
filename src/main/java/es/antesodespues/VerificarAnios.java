package es.antesodespues;

import es.antesodespues.modelo.Cancion;
import es.antesodespues.modelo.CatalogoCsv;
import es.antesodespues.modelo.servicio.MusicaFacade;

import java.io.IOException;
import java.util.OptionalInt;

/**
 * Compara los años de canciones.csv con MusicBrainz y avisa de las diferencias.
 * Ejecutar: mvn compile exec:java -Dexec.mainClass=es.antesodespues.VerificarAnios
 */
public class VerificarAnios {

    public static void main(String[] args) throws InterruptedException {
        MusicaFacade musica = new MusicaFacade();
        int revisar = 0;
        for (Cancion c : CatalogoCsv.cargar().canciones()) {
            String resultado;
            try {
                OptionalInt anio = musica.primerAnio(c);
                if (anio.isEmpty()) {
                    resultado = "SIN DATOS";
                } else if (anio.getAsInt() == c.anio()) {
                    resultado = "OK";
                } else {
                    resultado = "REVISAR: MusicBrainz dice " + anio.getAsInt();
                }
            } catch (IOException e) {
                resultado = "ERROR: " + e.getMessage();
            }
            if (!resultado.equals("OK")) {
                revisar++;
            }
            System.out.printf("%d  %s - %s: %s%n", c.anio(), c.artista(), c.titulo(), resultado);
            Thread.sleep(1100); // máximo una petición por segundo
        }
        System.out.println("Canciones por revisar a mano: " + revisar);
    }
}
