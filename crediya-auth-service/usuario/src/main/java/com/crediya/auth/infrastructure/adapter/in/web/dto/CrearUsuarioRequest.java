package com.crediya.auth.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Cuerpo del POST /api/v1/usuarios.
 *
 * <p>Las anotaciones validan la "forma" del JSON antes de entrar al dominio.
 * El dominio vuelve a validar: nunca confiamos en una sola capa. La clave
 * llega en texto plano y se cifra en el caso de uso antes de persistirse.</p>
 */
public record CrearUsuarioRequest(

        @NotBlank(message = "El campo 'nombres' es obligatorio")
        @Size(max = 100, message = "El campo 'nombres' no puede superar 100 caracteres")
        String nombres,

        @NotBlank(message = "El campo 'apellidos' es obligatorio")
        @Size(max = 100, message = "El campo 'apellidos' no puede superar 100 caracteres")
        String apellidos,

        @JsonAlias("fecha_nacimiento")
        @Past(message = "El campo 'fecha_nacimiento' debe ser una fecha pasada")
        LocalDate fechaNacimiento,

        @Size(max = 255, message = "El campo 'direccion' no puede superar 255 caracteres")
        String direccion,

        @Size(max = 30, message = "El campo 'telefono' no puede superar 30 caracteres")
        String telefono,

        @JsonAlias("correo_electronico")
        @NotBlank(message = "El campo 'correo_electronico' es obligatorio")
        @Email(message = "El campo 'correo_electronico' no tiene un formato valido")
        @Size(max = 150, message = "El campo 'correo_electronico' no puede superar 150 caracteres")
        String correoElectronico,

        @JsonAlias({"documento_identidad", "documento"})
        @NotBlank(message = "El campo 'documento_identidad' es obligatorio")
        @Pattern(regexp = "^[0-9]{6,12}$",
                message = "El campo 'documento_identidad' debe contener entre 6 y 12 digitos numericos")
        String documentoIdentidad,

        @JsonAlias("salario_base")
        @NotNull(message = "El campo 'salario_base' es obligatorio")
        @DecimalMin(value = "0.0", message = "El campo 'salario_base' no puede ser negativo")
        @DecimalMax(value = "15000000.0", message = "El campo 'salario_base' no puede superar 15000000")
        @Digits(integer = 10, fraction = 2, message = "El campo 'salario_base' admite maximo 2 decimales")
        BigDecimal salarioBase,

        @JsonAlias({"password", "contrasena", "contraseña"})
        @NotBlank(message = "El campo 'clave' es obligatorio")
        @Size(min = 8, max = 72, message = "El campo 'clave' debe tener entre 8 y 72 caracteres")
        String clave
) {
}
