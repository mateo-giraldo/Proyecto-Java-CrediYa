package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando un token JWT no es valido, fue alterado o expiro.
 * El manejador global la traduce a HTTP 401.
 */
public class TokenInvalidoException extends RuntimeException {

    public TokenInvalidoException(String mensaje) {
        super(mensaje);
    }
}
