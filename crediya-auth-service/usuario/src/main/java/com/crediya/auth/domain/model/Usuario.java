package com.crediya.auth.domain.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Modelo de dominio de un usuario.
 *
 * <p>Es un {@code record}: inmutable y sin dependencias de Spring ni de JPA.
 * El dominio no sabe como se guarda el usuario, solo representa sus datos.</p>
 *
 * <p>{@code id} es {@code null} mientras el usuario aun no ha sido persistido.</p>
 */
public record Usuario(
        Long id,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        BigDecimal salarioBase,
        Rol rol
) {

    public Usuario {
        Objects.requireNonNull(rol, "El rol del usuario es obligatorio");
    }
}
