package com.crediya.solicitudes.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;

/**
 * Propiedades del token JWT compartidas con el microservicio de autenticacion.
 */
@ConfigurationProperties(prefix = "crediya.security.jwt")
public record JwtProperties(String secret, long expirationMinutes) {

    private static final int LONGITUD_MINIMA_SECRETO = 32;

    public JwtProperties {
        if (secret == null
                || secret.getBytes(StandardCharsets.UTF_8).length < LONGITUD_MINIMA_SECRETO) {
            throw new IllegalArgumentException(
                    "El secreto JWT debe tener al menos " + LONGITUD_MINIMA_SECRETO + " bytes");
        }
        if (expirationMinutes <= 0) {
            expirationMinutes = 60;
        }
    }
}
