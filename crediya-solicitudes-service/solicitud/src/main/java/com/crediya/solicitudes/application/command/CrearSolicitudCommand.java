package com.crediya.solicitudes.application.command;

import java.math.BigDecimal;

public record CrearSolicitudCommand(
        String documentoIdentidad,
        BigDecimal monto,
        Integer plazoMeses,
        String tipoPrestamo
) {
}
