package com.crediya.solicitudes.infrastructure.adapter.in.web.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Respuesta uniforme para cualquier error expuesto por la API.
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
