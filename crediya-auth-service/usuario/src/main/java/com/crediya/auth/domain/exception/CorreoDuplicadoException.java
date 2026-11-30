package com.crediya.auth.domain.exception;

/**
 * Se lanza cuando ya existe un usuario registrado con el mismo correo electronico.
 * El manejador global la traduce a un HTTP 409 (Conflict).
 */
public class CorreoDuplicadoException extends RuntimeException {

    public CorreoDuplicadoException(String correoElectronico) {
        super("El correo electronico ya se encuentra registrado: " + correoElectronico);
    }
}
