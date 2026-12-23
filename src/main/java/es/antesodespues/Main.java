package es.antesodespues;

import es.antesodespues.controlador.JuegoController;
import es.antesodespues.modelo.Catalogo;
import es.antesodespues.modelo.CatalogoCsv;
import es.antesodespues.modelo.DirectorDeRonda;
import es.antesodespues.modelo.DirectorSimple;
import es.antesodespues.modelo.agente.Agente;
import es.antesodespues.modelo.agente.Modelo;
import es.antesodespues.modelo.agente.Traza;
import es.antesodespues.modelo.harness.DirectorAgente;
import es.antesodespues.modelo.harness.TrazaConsola;
import es.antesodespues.modelo.harness.TrazaJsonl;
import es.antesodespues.modelo.ia.ModeloOllama;
import es.antesodespues.modelo.ia.ModeloSimulado;
import es.antesodespues.modelo.modo.ModoAnio;
import es.antesodespues.modelo.modo.ModoArtista;
import es.antesodespues.modelo.modo.ModoJuego;
import es.antesodespues.modelo.servicio.MusicaFacade;
import es.antesodespues.modelo.servicio.ReproductorMp3;
import es.antesodespues.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Punto de montaje: el único sitio que conoce las clases concretas.
 * Uso: mvn compile exec:java                      (Ollama)
 *      mvn compile exec:java -Dexec.args=--simulado (sin IA)
 *      -Dollama.modelo=llama3.1                   (otro modelo)
 */
public class Main {

    private static final String MODELO_POR_DEFECTO = "qwen2.5:7b";

    public static void main(String[] args) {
        Random azar = new Random();
        Catalogo catalogo = CatalogoCsv.cargar();
        List<ModoJuego> modos = List.of(new ModoAnio(), new ModoArtista());

        String nombreModelo = System.getProperty("ollama.modelo", MODELO_POR_DEFECTO);
        boolean simulado = Arrays.asList(args).contains("--simulado");
        Modelo modelo;
        String info;
        if (!simulado && ModeloOllama.disponible(ModeloOllama.URL_LOCAL, nombreModelo)) {
            ModeloOllama ollama = new ModeloOllama(ModeloOllama.URL_LOCAL, nombreModelo, Duration.ofSeconds(90));
            Thread calentar = new Thread(ollama::calentar, "calentar-modelo"); // mientras se está en el menú
            calentar.setDaemon(true);
            calentar.start();
            modelo = ollama;
            info = "Agente: Ollama (" + nombreModelo + ")";
        } else {
            if (!simulado) {
                System.err.println("No encuentro Ollama con el modelo " + nombreModelo
                        + ". Ábrelo y ejecuta: ollama pull " + nombreModelo + ". Sigo en modo simulado.");
            }
            modelo = new ModeloSimulado(azar);
            info = "Agente: modo simulado (sin IA)";
        }

        TrazaJsonl ficheroTraza = TrazaJsonl.nuevaSesion(Path.of("trazas"));
        Traza traza = Traza.ambas(ficheroTraza, new TrazaConsola());
        DirectorDeRonda director = new DirectorAgente(new Agente(modelo, traza), catalogo,
                new DirectorSimple(catalogo, azar), azar);
        System.out.println(info + ". Traza: " + ficheroTraza.fichero().toAbsolutePath());

        SwingUtilities.invokeLater(() -> new JuegoController(new VentanaPrincipal(), modos, director,
                new MusicaFacade(), new ReproductorMp3(), info, SwingUtilities::invokeLater).iniciar());
    }
}
