package com.crediya.solicitudes.infrastructure.adapter.out.messaging;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.port.out.SolicitudEventPublisherPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Adaptador local del publicador de eventos.
 *
 * Para esta historia se trabaja sin infraestructura externa (no se requiere SQS
 * ni LocalStack). El evento se deja en el log con el traceId actual; el contrato
 * del puerto permite reemplazar esta implementacion por un publicador SQS real.
 */
@Component
public class SqsSolicitudEventPublisherAdapter implements SolicitudEventPublisherPort {

    private static final Logger log = LoggerFactory.getLogger(SqsSolicitudEventPublisherAdapter.class);

    @Override
    public void publicarSolicitudRegistrada(SolicitudPrestamo solicitud) {
        log.info("Evento SolicitudRegistrada id={} documento={} monto={} plazoMeses={} "
                        + "tipoPrestamo={} estado={} fechaSolicitud={}",
                solicitud.id(),
                enmascararDocumento(solicitud.documentoIdentidad()),
                solicitud.monto(),
                solicitud.plazoMeses(),
                solicitud.tipoPrestamo().codigo(),
                solicitud.estado(),
                solicitud.fechaSolicitud());
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
