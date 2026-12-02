package com.crediya.solicitudes.domain.port.out;

/**
 * Puerto de salida para validar que el cliente que radica la solicitud exista.
 */
public interface ClienteConsultaPort {

    boolean existeClienteActivo(String documentoIdentidad);
}
