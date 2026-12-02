package com.crediya.solicitudes.domain.port.in;

import com.crediya.solicitudes.application.command.CrearSolicitudCommand;
import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;

public interface RegistrarSolicitudUseCase {

    SolicitudCreadaResponse registrar(CrearSolicitudCommand command);
}
