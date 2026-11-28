package pe.edu.upeu.bibliotech.exception;

/** Una regla de negocio (RN-01..RN-04) no se cumple: responde 400. */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String mensaje) { super(mensaje); }
}
