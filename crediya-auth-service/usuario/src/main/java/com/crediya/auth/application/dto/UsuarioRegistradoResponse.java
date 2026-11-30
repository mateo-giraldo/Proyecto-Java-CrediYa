package com.crediya.auth.application.dto;

import com.crediya.auth.domain.model.Usuario;

/**
 * Respuesta que devuelve el caso de uso al registrarse un usuario.
 */
public record UsuarioRegistradoResponse(
        Long id,
        String nombres,
        String apellidos,
        String correoElectronico,
        String rol,
        String mensaje
) {

    public static UsuarioRegistradoResponse desde(Usuario usuario) {
        return new UsuarioRegistradoResponse(
                usuario.id(),
                usuario.nombres(),
                usuario.apellidos(),
                usuario.correoElectronico(),
                usuario.rol().name(),
                "Usuario registrado exitosamente"
        );
    }
}
