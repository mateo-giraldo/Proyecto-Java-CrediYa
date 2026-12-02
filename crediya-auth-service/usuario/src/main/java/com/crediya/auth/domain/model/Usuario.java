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
 * <p>{@code id} es {@code null} mientras el usuario aun no ha sido persistido.
 * {@code claveHash} contiene SIEMPRE la clave cifrada; la clave en texto plano
 * nunca entra al modelo de dominio ni se persiste.</p>
 */
public record Usuario(
        Long id,
        String nombres,
        String apellidos,
        LocalDate fechaNacimiento,
        String direccion,
        String telefono,
        String correoElectronico,
        String documentoIdentidad,
        BigDecimal salarioBase,
        String claveHash,
        Rol rol
) {

    public Usuario {
        Objects.requireNonNull(rol, "El rol del usuario es obligatorio");
        Objects.requireNonNull(correoElectronico, "El correo electronico es obligatorio");
        Objects.requireNonNull(documentoIdentidad, "El documento de identidad es obligatorio");
        Objects.requireNonNull(claveHash, "La clave cifrada es obligatoria");
    }
}
