package com.crediya.solicitudes.domain.exception;

/**
 * Se lanza cuando un token JWT no es valido, fue alterado o expiro. HTTP 401.
 */
public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}
