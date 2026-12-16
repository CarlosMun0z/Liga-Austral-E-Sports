package cl.carlos.liga_austral.dao;

public class PersistenciaException extends Exception {
    private static final long serialVersionUID = 1L;
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
    public PersistenciaException(String mensaje, Throwable cause) {
        super(mensaje, cause);
    }
}
