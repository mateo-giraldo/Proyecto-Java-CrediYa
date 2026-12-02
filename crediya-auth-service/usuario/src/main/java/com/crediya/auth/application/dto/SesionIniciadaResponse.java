package com.crediya.auth.application.dto;

import com.crediya.auth.domain.model.Usuario;

import java.time.Instant;

/**
 * Respuesta del inicio de sesion.
 *
 * <p>Incluye el token JWT y los datos basicos del usuario para que el
 * frontend pueda mostrar u ocultar funcionalidades segun su rol.</p>
 */
public record SesionIniciadaResponse(
        String token,
        String tipoToken,
        long expiraEnSegundos,
        Instant expiraEn,
        Long usuarioId,
        String nombres,
        String correoElectronico,
        String documentoIdentidad,
        String rol,
        String mensaje
) {

    public static SesionIniciadaResponse desde(Usuario usuario,
                                               String token,
                                               long expiraEnSegundos,
                                               Instant expiraEn) {
        return new SesionIniciadaResponse(
                token,
                "Bearer",
                expiraEnSegundos,
                expiraEn,
                usuario.id(),
                usuario.nombres(),
                usuario.correoElectronico(),
                usuario.documentoIdentidad(),
                usuario.rol().name(),
                "Sesion iniciada exitosamente"
        );
    }
}
