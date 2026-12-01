package com.crediya.solicitudes.domain.exception;

/**
 * Se lanza cuando el tipo de prestamo solicitado no existe o no esta activo.
 */
public class TipoPrestamoNoExisteException extends RuntimeException {

    public TipoPrestamoNoExisteException(String identificador) {
        super("El tipo de préstamo '" + identificador + "' no existe o no está activo");
    }
}
