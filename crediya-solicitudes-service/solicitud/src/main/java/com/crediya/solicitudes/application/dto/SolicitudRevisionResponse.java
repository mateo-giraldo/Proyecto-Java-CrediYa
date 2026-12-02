package com.crediya.solicitudes.application.dto;

import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Fila del listado que consume el asesor.
 *
 * <p>Incluye los datos solicitados por la HU4: monto, plazo, email, nombre,
 * tipo de prestamo, tasa de interes, estado, salario base y deuda mensual de
 * las solicitudes aprobadas.</p>
 */
public record SolicitudRevisionResponse(
        Long id,
        String documentoIdentidad,
        BigDecimal monto,
        Integer plazoMeses,
        String email,
        String nombre,
        String tipoPrestamo,
        String nombreTipoPrestamo,
        BigDecimal tasaInteres,
        String estadoSolicitud,
        String estadoDescripcion,
        BigDecimal salarioBase,
        BigDecimal deudaTotalMensualSolicitudesAprobadas,
        LocalDateTime fechaSolicitud
) {

    public static SolicitudRevisionResponse desde(SolicitudRevisionDetalle detalle) {
        return new SolicitudRevisionResponse(
                detalle.id(),
                detalle.solicitante().documentoIdentidad(),
                detalle.monto(),
                detalle.plazoMeses(),
                detalle.solicitante().correoElectronico(),
                detalle.solicitante().nombreCompleto(),
                detalle.tipoPrestamo(),
                detalle.nombreTipoPrestamo(),
                detalle.tasaInteres(),
                detalle.estado().name(),
                detalle.estado().getDescripcion(),
                detalle.solicitante().salarioBase(),
                detalle.deudaTotalMensualSolicitudesAprobadas(),
                detalle.fechaSolicitud()
        );
    }
}
