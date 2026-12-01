package com.crediya.solicitudes.domain.exception;

/**
 * Se lanza cuando el documento de identidad no corresponde a un cliente activo.
 */
public class ClienteNoEncontradoException extends RuntimeException {

    public ClienteNoEncontradoException(String documentoIdentidad) {
        super("No existe un cliente activo con documento de identidad '" + documentoIdentidad + "'");
    }
}
