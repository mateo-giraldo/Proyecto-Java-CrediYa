package com.crediya.solicitudes.domain.model;

import java.util.Objects;

/**
 * Usuario autenticado obtenido de un token JWT valido.
 *
 * <p>El documento de identidad es la fuente de verdad para garantizar que un
 * cliente solo registre solicitudes a su propio nombre.</p>
 */
public record UsuarioAutenticado(
        Long id,
        String correoElectronico,
        String documentoIdentidad,
        RolUsuario rol
) {

    public UsuarioAutenticado {
        Objects.requireNonNull(documentoIdentidad, "El documento del usuario autenticado es obligatorio");
        Objects.requireNonNull(rol, "El rol del usuario autenticado es obligatorio");
    }
}
