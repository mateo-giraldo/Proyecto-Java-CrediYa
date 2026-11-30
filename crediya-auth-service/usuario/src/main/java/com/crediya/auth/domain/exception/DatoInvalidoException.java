package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando los datos de un usuario no cumplen las reglas del negocio.
 * El manejador global la traduce a un HTTP 400 con un mensaje claro.
 */
public class DatoInvalidoException extends RuntimeException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
