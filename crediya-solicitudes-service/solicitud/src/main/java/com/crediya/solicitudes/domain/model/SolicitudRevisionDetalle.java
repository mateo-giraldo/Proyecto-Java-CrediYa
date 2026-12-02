package com.crediya.solicitudes.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Vista de una solicitud preparada para la revision de un asesor.
 *
 * <p>Es un modelo de solo lectura: agrupa la solicitud, los datos del
 * solicitante y la deuda mensual ya calculada. No contiene anotaciones de
 * persistencia ni de Spring.</p>
 */
public record SolicitudRevisionDetalle(
        Long id,
        BigDecimal monto,
        Integer plazoMeses,
        DatosSolicitante solicitante,
        String tipoPrestamo,
        String nombreTipoPrestamo,
        BigDecimal tasaInteres,
        EstadoSolicitud estado,
        LocalDateTime fechaSolicitud,
        BigDecimal deudaTotalMensualSolicitudesAprobadas
) {

    public SolicitudRevisionDetalle {
        Objects.requireNonNull(id, "El id de la solicitud es obligatorio");
        Objects.requireNonNull(monto, "El monto de la solicitud es obligatorio");
        Objects.requireNonNull(plazoMeses, "El plazo de la solicitud es obligatorio");
        Objects.requireNonNull(solicitante, "Los datos del solicitante son obligatorios");
        Objects.requireNonNull(tipoPrestamo, "El tipo de prestamo es obligatorio");
        Objects.requireNonNull(estado, "El estado de la solicitud es obligatorio");
        deudaTotalMensualSolicitudesAprobadas = deudaTotalMensualSolicitudesAprobadas == null
                ? BigDecimal.ZERO
                : deudaTotalMensualSolicitudesAprobadas;
    }

    /**
     * Devuelve una copia con la deuda mensual calculada por el dominio.
     */
    public SolicitudRevisionDetalle conDeudaTotalMensual(BigDecimal deudaTotalMensual) {
        return new SolicitudRevisionDetalle(
                id,
                monto,
                plazoMeses,
                solicitante,
                tipoPrestamo,
                nombreTipoPrestamo,
                tasaInteres,
                estado,
                fechaSolicitud,
                deudaTotalMensual
        );
    }
}
