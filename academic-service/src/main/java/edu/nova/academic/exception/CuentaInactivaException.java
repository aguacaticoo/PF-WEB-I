package edu.nova.academic.exception;

public class CuentaInactivaException extends RuntimeException {

    public CuentaInactivaException(String message) {
        super(message);
    }
}