package com.crediya.auth.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Cuerpo del POST /api/v1/login.
 *
 * <p>Se aceptan alias para que el frontend pueda enviar nombres habituales
 * como {@code correo}, {@code email} o {@code password} sin romper el contrato
 * principal en espanol.</p>
 */
public record LoginRequest(

        @JsonAlias({"correo", "email", "correo_electronico"})
        @NotBlank(message = "El campo 'correo_electronico' es obligatorio")
        @Email(message = "El campo 'correo_electronico' no tiene un formato valido")
        @Size(max = 150, message = "El campo 'correo_electronico' no puede superar 150 caracteres")
        String correoElectronico,

        @JsonAlias({"password", "contrasena", "contraseña"})
        @NotBlank(message = "El campo 'clave' es obligatorio")
        @Size(max = 72, message = "El campo 'clave' no puede superar 72 caracteres")
        String clave
) {
}
