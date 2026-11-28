package pe.edu.upeu.bibliotech.exception;

/** El libro, estudiante o préstamo buscado no existe: responde 404. */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String mensaje) { super(mensaje); }
}
