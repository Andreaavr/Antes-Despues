package es.antesodespues.modelo;

/**
 * Nivel que elige el jugador. Marca entre qué dificultades puede moverse el agente,
 * cuántas vidas hay y si se pueden pedir pistas.
 */
public enum Nivel {

    BAJA("Baja", 1, 2, 5, true),
    MEDIA("Media", 2, 4, 3, true),
    ALTA("Alta", 4, 5, 2, false);

    private final String nombre;
    private final int dificultadMinima;
    private final int dificultadMaxima;
    private final int vidas;
    private final boolean pistas;

    Nivel(String nombre, int dificultadMinima, int dificultadMaxima, int vidas, boolean pistas) {
        this.nombre = nombre;
        this.dificultadMinima = dificultadMinima;
        this.dificultadMaxima = dificultadMaxima;
        this.vidas = vidas;
        this.pistas = pistas;
    }

    public String nombre() {
        return nombre;
    }

    public int dificultadMinima() {
        return dificultadMinima;
    }

    public int dificultadMaxima() {
        return dificultadMaxima;
    }

    public int vidas() {
        return vidas;
    }

    public boolean permitePistas() {
        return pistas;
    }

    public boolean admite(int dificultad) {
        return dificultad >= dificultadMinima && dificultad <= dificultadMaxima;
    }

    /** Ajusta una dificultad al rango del nivel. */
    public int ajustar(int dificultad) {
        return Math.max(dificultadMinima, Math.min(dificultadMaxima, dificultad));
    }

    /** Por ejemplo: "Media (dificultad de 2 a 4)". */
    public String describir() {
        return nombre + " (dificultad de " + dificultadMinima + " a " + dificultadMaxima + ")";
    }
}
