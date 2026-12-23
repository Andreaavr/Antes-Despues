package es.antesodespues.modelo.agente;

/** El modelo no ha podido responder (sin conexión, tiempo agotado, respuesta ilegible...). */
public class ErrorModelo extends Exception {

    private static final long serialVersionUID = 1L;

    public ErrorModelo(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
