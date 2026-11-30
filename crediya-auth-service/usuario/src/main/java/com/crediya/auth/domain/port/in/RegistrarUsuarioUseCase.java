package com.crediya.auth.domain.port.in;

import com.crediya.auth.application.command.RegistrarUsuarioCommand;
import com.crediya.auth.application.dto.UsuarioRegistradoResponse;

/**
 * Puerto de entrada (caso de uso) para registrar un usuario.
 *
 * <p>La capa web depende de esta interfaz, no de la implementacion.
 * Asi podemos cambiar la implementacion sin tocar el controlador.</p>
 */
public interface RegistrarUsuarioUseCase {

    UsuarioRegistradoResponse registrar(RegistrarUsuarioCommand command);
}
