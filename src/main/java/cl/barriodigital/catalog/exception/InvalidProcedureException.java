package cl.barriodigital.catalog.exception;

/** La definición de un trámite no es coherente (claves repetidas, lista sin opciones…). */
public class InvalidProcedureException extends RuntimeException {

    public InvalidProcedureException(String message) {
        super(message);
    }
}
