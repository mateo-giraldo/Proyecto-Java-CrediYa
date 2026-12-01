package com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Solicitud de prestamo registrada por un cliente de CrediYa.
 */
public record SolicitudPrestamo(
        Long id,
        String documentoIdentidad,
        BigDecimal monto,
        Integer plazoMeses,
        TipoPrestamo tipoPrestamo,
        EstadoSolicitud estado,
        LocalDateTime fechaSolicitud
) {

    public SolicitudPrestamo {
        Objects.requireNonNull(documentoIdentidad, "El documento de identidad es obligatorio");
        Objects.requireNonNull(monto, "El monto es obligatorio");
        Objects.requireNonNull(plazoMeses, "El plazo es obligatorio");
        Objects.requireNonNull(tipoPrestamo, "El tipo de prestamo es obligatorio");
        Objects.requireNonNull(estado, "El estado de la solicitud es obligatorio");
        Objects.requireNonNull(fechaSolicitud, "La fecha de la solicitud es obligatoria");
    }

    /**
     * Crea una solicitud nueva en el estado inicial del flujo de negocio.
     */
    public static SolicitudPrestamo nueva(
            String documentoIdentidad,
            BigDecimal monto,
            Integer plazoMeses,
            TipoPrestamo tipoPrestamo,
            LocalDateTime fechaSolicitud
    ) {
        return new SolicitudPrestamo(
                null,
                documentoIdentidad,
                monto,
                plazoMeses,
                tipoPrestamo,
                EstadoSolicitud.PENDIENTE_DE_REVISION,
                fechaSolicitud
        );
    }
}
