package com.crediya.auth.domain.model;

/**
 * Datos minimos del usuario que viajan dentro de un token JWT ya validado.
 *
 * <p>Es un modelo de dominio para que los adaptadores de seguridad no
 * dependan directamente de la libreria de JWT.</p>
 */
public record UsuarioAutenticado(
        Long id,
        String correoElectronico,
        String documentoIdentidad,
        String nombres,
        Rol rol
) {
}
