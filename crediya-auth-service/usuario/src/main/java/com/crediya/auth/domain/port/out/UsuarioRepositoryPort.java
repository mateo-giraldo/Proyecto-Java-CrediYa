package com.crediya.auth.domain.port.out;

import com.crediya.auth.domain.model.Usuario;

import java.util.Optional;

/**
 * Puerto de salida para la persistencia de usuarios.
 *
 * <p>El dominio solo conoce esta interfaz; la implementacion real
 * (JPA, Mongo, etc.) vive en infraestructura.</p>
 */
public interface UsuarioRepositoryPort {

    /**
     * Indica si ya existe un usuario con ese correo electronico.
     */
    boolean existePorCorreoElectronico(String correoElectronico);

    /**
     * Indica si ya existe un usuario con ese documento de identidad.
     */
    boolean existePorDocumentoIdentidad(String documentoIdentidad);

    /**
     * Busca un usuario por su correo electronico (normalizado en minusculas).
     */
    Optional<Usuario> buscarPorCorreoElectronico(String correoElectronico);

    /**
     * Guarda un usuario y devuelve el usuario con el id asignado.
     */
    Usuario guardar(Usuario usuario);
}
