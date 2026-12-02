package com.crediya.auth.domain.port.in;

import com.crediya.auth.application.command.IniciarSesionCommand;
import com.crediya.auth.application.dto.SesionIniciadaResponse;

/**
 * Puerto de entrada (caso de uso) para iniciar sesion con correo y clave.
 */
public interface IniciarSesionUseCase {

    SesionIniciadaResponse iniciarSesion(IniciarSesionCommand command);
}
