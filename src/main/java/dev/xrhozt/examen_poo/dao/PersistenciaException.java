package dev.xrhozt.examen_poo.dao;

public class PersistenciaException extends RuntimeException {

    public PersistenciaException(String message) {
        super(message);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
