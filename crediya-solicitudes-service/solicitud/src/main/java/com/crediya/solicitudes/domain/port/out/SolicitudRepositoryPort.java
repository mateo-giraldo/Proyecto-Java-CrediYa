package com.crediya.solicitudes.domain.port.out;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;

public interface SolicitudRepositoryPort {

    SolicitudPrestamo guardar(SolicitudPrestamo solicitud);
}
