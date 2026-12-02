package com.crediya.solicitudes.domain.port.out;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;

/**
 * Puerto de salida para publicar eventos de dominio. En local el adaptador
 * escribe el evento en el log; en un entorno distribuido puede publicarse en SQS.
 */
public interface SolicitudEventPublisherPort {

    void publicarSolicitudRegistrada(SolicitudPrestamo solicitud);
}
