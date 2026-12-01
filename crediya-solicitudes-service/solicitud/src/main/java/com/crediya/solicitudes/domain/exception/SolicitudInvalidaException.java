package com.crediya.solicitudes.domain.exception;

/**
 * Se lanza cuando la informacion de la solicitud no cumple las reglas de negocio.
 */
public class SolicitudInvalidaException extends RuntimeException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
