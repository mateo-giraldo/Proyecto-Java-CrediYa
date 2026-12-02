package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando un usuario autenticado no tiene el rol necesario para
 * ejecutar una operacion. El manejador global la traduce a HTTP 403.
 */
public class ClienteNoAutorizadoException extends RuntimeException {

    public ClienteNoAutorizadoException() {
        super("No tiene permisos para realizar esta operacion");
    }

    public ClienteNoAutorizadoException(String mensaje) {
        super(mensaje);
    }
}
