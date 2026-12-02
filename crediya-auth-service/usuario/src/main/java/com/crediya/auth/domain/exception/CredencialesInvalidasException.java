package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando el correo no existe o la clave no coincide.
 *
 * <p>El mensaje es deliberadamente generico para no revelar si un correo
 * esta registrado o no (evita enumeracion de usuarios). El manejador global
 * la traduce a HTTP 401.</p>
 */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("El correo electronico o la clave son incorrectos");
    }
}
