package com.crediya.auth.infrastructure.adapter.in.web.mapper;

import com.crediya.auth.application.command.IniciarSesionCommand;
import com.crediya.auth.infrastructure.adapter.in.web.dto.LoginRequest;
import org.springframework.stereotype.Component;

/**
 * Convierte el DTO de login en el command del caso de uso.
 */
@Component
public class LoginWebMapper {

    public IniciarSesionCommand aCommand(LoginRequest request) {
        return new IniciarSesionCommand(
                request.correoElectronico(),
                request.clave()
        );
    }
}
