package com.crediya.auth.infrastructure.adapter.in.web.mapper;

import com.crediya.auth.application.command.RegistrarUsuarioCommand;
import com.crediya.auth.infrastructure.adapter.in.web.dto.CrearUsuarioRequest;
import org.springframework.stereotype.Component;

/**
 * Convierte el DTO web (JSON) en el command que entiende el caso de uso.
 * Asi el controlador no conoce los detalles del dominio.
 */
@Component
public class UsuarioWebMapper {

    public RegistrarUsuarioCommand aCommand(CrearUsuarioRequest request) {
        return new RegistrarUsuarioCommand(
                request.nombres(),
                request.apellidos(),
                request.fechaNacimiento(),
                request.direccion(),
                request.telefono(),
                request.correoElectronico(),
                request.documentoIdentidad(),
                request.salarioBase(),
                request.clave()
        );
    }
}
