package es.antesodespues.modelo;

import es.antesodespues.modelo.estado.EstadoPartida;
import es.antesodespues.modelo.estado.Preparando;

/**
 * PATRÓN ESTADO (contexto). La partida delega cada acción en su estado actual,
 * y es el estado quien decide si la acción está permitida y qué estado viene después.
 */
public class Partida implements EstadoJugador {

    private final Nivel nivel;
    private final Historial historial = new Historial();
    private EstadoPartida estado = new Preparando();
    private Pregunta pregunta;
    private int vidas;
    private int racha;
    private int mejorRacha;
    private int puntos;

    public Partida(Nivel nivel) {
        this.nivel = nivel;
        this.vidas = nivel.vidas();
    }

    /** Partida de nivel medio. */
    public Partida() {
        this(Nivel.MEDIA);
    }

    // --- Acciones: devuelven false si el estado actual no las permite ---

    public boolean presentar(Pregunta nueva) {
        return estado.presentar(this, nueva);
    }

    public boolean responder(int opcion) {
        return estado.responder(this, opcion);
    }

    public boolean continuar() {
        return estado.continuar(this);
    }

    public boolean terminar() {
        return estado.terminar(this);
    }

    // --- Operaciones reservadas a los estados (paquete modelo.estado). ArquitecturaTest (M4)
    //     comprueba que nadie más las llama ---

    public void cambiarEstado(EstadoPartida nuevo) {
        this.estado = nuevo;
    }

    public void ponerPregunta(Pregunta nueva) {
        this.pregunta = nueva;
    }

    public void anotarRespuesta(boolean acertada) {
        historial.anotar(pregunta, acertada);
        if (acertada) {
            racha++;
            mejorRacha = Math.max(mejorRacha, racha);
            puntos += 100 * pregunta.dificultad();
        } else {
            racha = 0;
            vidas--;
        }
    }

    // --- Consultas ---

    public boolean terminada() {
        return estado.esFinal();
    }

    @Override
    public Nivel nivel() {
        return nivel;
    }

    @Override
    public Historial historial() {
        return historial;
    }

    public Pregunta pregunta() {
        return pregunta;
    }

    @Override
    public int vidas() {
        return vidas;
    }

    @Override
    public int racha() {
        return racha;
    }

    public int mejorRacha() {
        return mejorRacha;
    }

    public int puntos() {
        return puntos;
    }
}
