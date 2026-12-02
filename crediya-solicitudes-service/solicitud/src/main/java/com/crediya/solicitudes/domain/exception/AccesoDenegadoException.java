package com.crediya.solicitudes.domain.exception;

/**
 * Se lanza cuando el usuario autenticado no es un cliente o intenta crear una
 * solicitud para un documento distinto al suyo. HTTP 403.
 */
public class AccesoDenegadoException extends RuntimeException {

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
