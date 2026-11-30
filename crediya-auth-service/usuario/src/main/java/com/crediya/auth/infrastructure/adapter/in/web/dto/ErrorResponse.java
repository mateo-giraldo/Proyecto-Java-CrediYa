package com.crediya.auth.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Estructura unica de error de la API.
 *
 * <p>Nunca exponemos stack traces ni mensajes internos de la base de datos:
 * el cliente recibe un mensaje entendible y el detalle queda en los logs.</p>
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> detalles
) {
}
