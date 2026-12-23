package es.antesodespues.modelo;

/** Una canción del catálogo. El año es el de su primera publicación. */
public record Cancion(int id, String artista, String titulo, int anio, String pais, String genero) {

    public int decada() {
        return anio / 10 * 10;
    }
}
