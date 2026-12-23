package es.antesodespues.modelo.ia;

import com.google.gson.JsonObject;
import es.antesodespues.modelo.Texto;
import es.antesodespues.modelo.agente.EsquemaHerramienta;
import es.antesodespues.modelo.agente.Llamada;
import es.antesodespues.modelo.agente.Mensaje;
import es.antesodespues.modelo.agente.Modelo;
import es.antesodespues.modelo.agente.RespuestaModelo;

import java.util.List;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Modelo con guion, para jugar y hacer la demo sin IA.
 * Imita a un modelo real y, de vez en cuando, comete a propósito errores típicos
 * (canción inexistente, dificultad fuera de rango, pista con números) para que se vea el harness.
 */
public class ModeloSimulado implements Modelo {

    private static final Pattern LINEA = Pattern.compile("id=(\\d+) \\| (.+?) – (.+?) \\| década (\\d+)");

    private final Random azar;
    private int tareasElegir;
    private int tareasPista;

    public ModeloSimulado(Random azar) {
        this.azar = azar;
    }

    @Override
    public RespuestaModelo siguiente(List<Mensaje> conversacion, List<EsquemaHerramienta> herramientas) {
        int paso = (int) conversacion.stream().filter(m -> m.rol() == Mensaje.Rol.ASISTENTE).count();
        String objetivo = conversacion.get(1).texto();
        boolean elegir = herramientas.stream().anyMatch(h -> h.nombre().equals("presentar_pregunta"));
        return elegir ? elegir(conversacion, objetivo, paso) : pista(objetivo, paso);
    }

    private RespuestaModelo elegir(List<Mensaje> conversacion, String objetivo, int paso) {
        if (paso == 0) {
            tareasElegir++;
            JsonObject filtro = new JsonObject();
            Integer peor = peorDecada(objetivo);
            if (peor != null) {
                filtro.addProperty("decada", peor);
            }
            return llamar("buscar_canciones", filtro);
        }
        String modos = buscar(objetivo, "Modos permitidos: (.+?)\\.");
        String primerModo = modos.split(", ")[0];
        if (paso == 1 && tareasElegir % 3 == 1) {
            JsonObject malo = new JsonObject();
            malo.addProperty("id", 9999);
            malo.addProperty("modo", primerModo);
            malo.addProperty("dificultad", 7);
            malo.addProperty("motivo", "Porque sí");
            return new RespuestaModelo("Propongo esta pregunta.", List.of(new Llamada("presentar_pregunta", malo)));
        }
        Matcher linea = lineaAlAzar(ultimaObservacion(conversacion, "buscar_canciones"));
        if (linea == null) {
            return llamar("buscar_canciones", new JsonObject());
        }
        String[] lista = modos.split(", ");
        JsonObject propuesta = new JsonObject();
        propuesta.addProperty("id", Integer.parseInt(linea.group(1)));
        propuesta.addProperty("modo", lista[azar.nextInt(lista.length)]);
        propuesta.addProperty("dificultad", dificultad(objetivo));
        propuesta.addProperty("motivo", "Elegí «" + linea.group(3) + "» para probarte con "
                + Texto.nombreDecada(Integer.parseInt(linea.group(4))) + ".");
        return llamar("presentar_pregunta", propuesta);
    }

    private RespuestaModelo pista(String objetivo, int paso) {
        if (paso == 0) {
            tareasPista++;
        }
        JsonObject args = new JsonObject();
        if (paso == 0 && tareasPista % 2 == 1) {
            args.addProperty("texto", "Salió hace más de 20 años.");
        } else {
            args.addProperty("texto", "Suena a " + buscar(objetivo, "género (.+?);")
                    + " y el artista es de " + buscar(objetivo, "país del artista: (.+?)\\. Escribe") + ".");
        }
        return llamar("proponer_pista", args);
    }

    private static RespuestaModelo llamar(String herramienta, JsonObject argumentos) {
        return new RespuestaModelo("", List.of(new Llamada(herramienta, argumentos)));
    }

    private static String ultimaObservacion(List<Mensaje> conversacion, String herramienta) {
        for (int i = conversacion.size() - 1; i >= 0; i--) {
            Mensaje m = conversacion.get(i);
            if (herramienta.equals(m.herramienta())) {
                return m.texto();
            }
        }
        return "";
    }

    /** Década con más fallos que aciertos, si la hay. */
    private static Integer peorDecada(String historial) {
        Matcher m = Pattern.compile("(\\d{4}): (\\d+)/(\\d+)").matcher(buscar(historial, "Por década[^:]*: (.*)"));
        Integer peor = null;
        int maxFallos = 0;
        while (m.find()) {
            int aciertos = Integer.parseInt(m.group(2));
            int fallos = Integer.parseInt(m.group(3)) - aciertos;
            if (fallos > aciertos && fallos > maxFallos) {
                maxFallos = fallos;
                peor = Integer.parseInt(m.group(1));
            }
        }
        return peor;
    }

    private Matcher lineaAlAzar(String observacion) {
        List<String> lineas = observacion.lines().filter(l -> l.startsWith("id=")).toList();
        if (lineas.isEmpty()) {
            return null;
        }
        Matcher m = LINEA.matcher(lineas.get(azar.nextInt(lineas.size())));
        return m.find() ? m : null;
    }

    private static int dificultad(String objetivo) {
        int racha = Integer.parseInt(buscar(objetivo, "Racha: (\\d+)"));
        int vidas = Integer.parseInt(buscar(objetivo, "Vidas: (\\d+)"));
        int minima = Integer.parseInt(buscar(objetivo, "dificultad de (\\d+)"));
        int maxima = Integer.parseInt(buscar(objetivo, "dificultad de \\d+ a (\\d+)"));
        return Math.max(minima, Math.min(maxima, minima + racha / 2 - (vidas == 1 ? 1 : 0)));
    }

    private static String buscar(String texto, String patron) {
        Matcher m = Pattern.compile(patron).matcher(texto);
        return m.find() ? m.group(1) : "";
    }
}
