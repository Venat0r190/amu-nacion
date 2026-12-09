package cl.duoc.amunacion.dao;

public class DatoInvalidoException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public DatoInvalidoException(String message) {
        super(message);
    }
}
