package es.antesodespues.modelo;

import java.util.List;
import java.util.Optional;

/** Canciones disponibles para jugar. */
public interface Catalogo {

    List<Cancion> canciones();

    default Optional<Cancion> porId(int id) {
        return canciones().stream().filter(c -> c.id() == id).findFirst();
    }
}
