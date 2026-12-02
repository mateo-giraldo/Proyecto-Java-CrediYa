package com.crediya.solicitudes.domain.port.in;

import com.crediya.solicitudes.application.command.CrearSolicitudCommand;
import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;

/**
 * Puerto de entrada (caso de uso) para registrar una solicitud de prestamo.
 *
 * <p>El usuario autenticado se pasa de forma explicita para que la regla de
 * "solo solicitudes propias" viva en la capa de aplicacion/dominio y no solo
 * dependa del controlador.</p>
 */
public interface RegistrarSolicitudUseCase {

    SolicitudCreadaResponse registrar(CrearSolicitudCommand command,
                                      UsuarioAutenticado usuarioAutenticado);
}
