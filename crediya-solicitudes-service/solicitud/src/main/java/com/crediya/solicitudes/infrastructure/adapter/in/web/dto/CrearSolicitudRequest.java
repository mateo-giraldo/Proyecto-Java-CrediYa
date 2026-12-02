package com.crediya.solicitudes.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Datos minimos que envia el cliente para registrar su solicitud.
 */
public record CrearSolicitudRequest(

        @NotBlank(message = "El campo 'documento_identidad' es obligatorio")
        @Pattern(regexp = "^[0-9]{6,12}$",
                message = "El campo 'documento_identidad' debe contener entre 6 y 12 digitos numericos")
        @JsonAlias({"documento_identidad", "documento"})
        String documentoIdentidad,

        @NotNull(message = "El campo 'monto' es obligatorio")
        @DecimalMin(value = "0.01", message = "El campo 'monto' debe ser mayor que cero")
        @Digits(integer = 12, fraction = 2,
                message = "El campo 'monto' admite maximo 2 decimales")
        @JsonAlias({"monto_solicitado", "valor"})
        BigDecimal monto,

        @NotNull(message = "El campo 'plazo_meses' es obligatorio")
        @Min(value = 1, message = "El campo 'plazo_meses' debe ser mayor que cero")
        @Max(value = 360, message = "El campo 'plazo_meses' no puede superar 360 meses")
        @JsonAlias({"plazo", "plazo_meses"})
        Integer plazoMeses,

        @NotBlank(message = "El campo 'tipo_prestamo' es obligatorio")
        @Size(max = 40, message = "El campo 'tipo_prestamo' no puede superar 40 caracteres")
        @JsonAlias({"tipo_prestamo", "tipoPrestamoId", "tipo_prestamo_id", "tipo"})
        String tipoPrestamo
) {
}
