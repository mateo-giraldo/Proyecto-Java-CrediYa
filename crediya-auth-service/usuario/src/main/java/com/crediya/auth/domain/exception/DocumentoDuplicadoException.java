package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando ya existe un usuario con el mismo documento de identidad.
 * El manejador global la traduce a HTTP 409.
 */
public class DocumentoDuplicadoException extends RuntimeException {

    public DocumentoDuplicadoException(String documentoIdentidad) {
        super("El documento de identidad ya se encuentra registrado: " + documentoIdentidad);
    }
}
