package com.crediya.solicitudes.application.dto;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Respuesta entregada al cliente cuando la solicitud queda registrada.
 */
public record SolicitudCreadaResponse(
        Long id,
        String documentoIdentidad,
        BigDecimal monto,
        Integer plazoMeses,
        String tipoPrestamo,
        String nombreTipoPrestamo,
        String estado,
        String estadoDescripcion,
        LocalDateTime fechaSolicitud,
        String mensaje
) {

    public static SolicitudCreadaResponse desde(SolicitudPrestamo solicitud) {
        return new SolicitudCreadaResponse(
                solicitud.id(),
                solicitud.documentoIdentidad(),
                solicitud.monto(),
                solicitud.plazoMeses(),
                solicitud.tipoPrestamo().codigo(),
                solicitud.tipoPrestamo().nombre(),
                solicitud.estado().name(),
                solicitud.estado().getDescripcion(),
                solicitud.fechaSolicitud(),
                "Solicitud registrada correctamente. Estado inicial: "
                        + solicitud.estado().getDescripcion()
        );
    }
}
