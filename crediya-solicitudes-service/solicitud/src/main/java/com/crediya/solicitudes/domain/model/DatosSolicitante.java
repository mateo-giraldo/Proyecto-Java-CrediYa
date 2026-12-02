package com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Datos del solicitante que el asesor necesita para tomar una decision.
 *
 * <p>En este proyecto el catalogo local de clientes mantiene una copia minima
 * sincronizada desde el microservicio de usuarios. Asi el listado de revision
 * no depende de una llamada HTTP adicional y sigue siendo 100% imperativo.</p>
 */
public record DatosSolicitante(
        String documentoIdentidad,
        String nombreCompleto,
        String correoElectronico,
        BigDecimal salarioBase
) {

    public DatosSolicitante {
        Objects.requireNonNull(documentoIdentidad, "El documento del solicitante es obligatorio");
        nombreCompleto = nombreCompleto == null ? "No disponible" : nombreCompleto.trim();
        salarioBase = salarioBase == null ? BigDecimal.ZERO : salarioBase;
    }
}
