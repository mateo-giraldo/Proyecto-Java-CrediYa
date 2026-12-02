package com.crediya.auth.domain.port.out;

import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.model.UsuarioAutenticado;

/**
 * Puerto de salida para la generacion y validacion de tokens de acceso.
 *
 * <p>El dominio no conoce JWT ni la libreria que lo implementa: solo sabe que
 * existe un token firmado que identifica al usuario y su rol.</p>
 */
public interface JwtTokenPort {

    /**
     * Genera un token firmado para un usuario ya autenticado.
     */
    String generarToken(Usuario usuario);

    /**
     * Valida la firma y la vigencia del token.
     *
     * @throws com.crediya.auth.domain.exception.TokenInvalidoException si el
     *         token es invalido, fue alterado o expiro.
     */
    UsuarioAutenticado validarToken(String token);

    /**
     * Tiempo de vigencia del token en segundos.
     */
    long expiracionEnSegundos();
}
