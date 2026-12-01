package com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Tipo de prestamo ofrecido por CrediYa. El codigo es el identificador de negocio
 * que usa el cliente al momento de registrar su solicitud.
 */
public record TipoPrestamo(
        Long id,
        String codigo,
        String nombre,
        BigDecimal tasaInteresAnual,
        BigDecimal montoMinimo,
        BigDecimal montoMaximo,
        Integer plazoMinimoMeses,
        Integer plazoMaximoMeses,
        boolean activo
) {

    public TipoPrestamo {
        Objects.requireNonNull(codigo, "El codigo del tipo de prestamo es obligatorio");
        Objects.requireNonNull(nombre, "El nombre del tipo de prestamo es obligatorio");
    }
}
