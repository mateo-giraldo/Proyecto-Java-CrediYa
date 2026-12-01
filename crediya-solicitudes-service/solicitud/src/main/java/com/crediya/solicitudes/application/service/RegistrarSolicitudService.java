package com.crediya.solicitudes.application.service;

import com.crediya.solicitudes.application.command.CrearSolicitudCommand;
import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import com.crediya.solicitudes.domain.port.out.ClienteConsultaPort;
import com.crediya.solicitudes.domain.port.out.SolicitudEventPublisherPort;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Caso de uso: registrar una solicitud de prestamo y dejarla pendiente de revision.
 *
 * Toda la operacion se ejecuta de forma imperativa y dentro de una transaccion
 * gestionada por Spring (@Transactional). Los errores de negocio se propagan como
 * excepciones de dominio y son traducidos por el manejador global de excepciones.
 */
@Service
public class RegistrarSolicitudService implements RegistrarSolicitudUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegistrarSolicitudService.class);

    private final SolicitudRepositoryPort solicitudRepository;
    private final TipoPrestamoRepositoryPort tipoPrestamoRepository;
    private final ClienteConsultaPort clienteConsultaPort;
    private final SolicitudEventPublisherPort solicitudEventPublisher;
    private final ReglasSolicitudDomainService reglasSolicitudDomainService;

    public RegistrarSolicitudService(
            SolicitudRepositoryPort solicitudRepository,
            TipoPrestamoRepositoryPort tipoPrestamoRepository,
            ClienteConsultaPort clienteConsultaPort,
            SolicitudEventPublisherPort solicitudEventPublisher,
            ReglasSolicitudDomainService reglasSolicitudDomainService
    ) {
        this.solicitudRepository = solicitudRepository;
        this.tipoPrestamoRepository = tipoPrestamoRepository;
        this.clienteConsultaPort = clienteConsultaPort;
        this.solicitudEventPublisher = solicitudEventPublisher;
        this.reglasSolicitudDomainService = reglasSolicitudDomainService;
    }

    @Override
    @Transactional
    public SolicitudCreadaResponse registrar(CrearSolicitudCommand command) {
        if (command == null) {
            throw new SolicitudInvalidaException("Los datos de la solicitud son obligatorios");
        }

        String documentoIdentidad = limpiar(command.documentoIdentidad());
        String identificadorTipoPrestamo = limpiar(command.tipoPrestamo());

        log.info("Iniciando registro de solicitud de prestamo documento={} tipoPrestamo={}",
                enmascararDocumento(documentoIdentidad), identificadorTipoPrestamo);

        reglasSolicitudDomainService.validarDatosSolicitud(
                documentoIdentidad, command.monto(), command.plazoMeses());

        boolean clienteExiste = clienteConsultaPort.existeClienteActivo(documentoIdentidad);
        reglasSolicitudDomainService.validarClienteActivo(documentoIdentidad, clienteExiste);

        TipoPrestamo tipoPrestamo = tipoPrestamoRepository.buscarPorIdentificador(identificadorTipoPrestamo)
                .orElseThrow(() -> new TipoPrestamoNoExisteException(identificadorTipoPrestamo));
        reglasSolicitudDomainService.validarTipoPrestamoDisponible(tipoPrestamo);

        SolicitudPrestamo solicitud = SolicitudPrestamo.nueva(
                documentoIdentidad,
                command.monto(),
                command.plazoMeses(),
                tipoPrestamo,
                LocalDateTime.now()
        );

        SolicitudPrestamo solicitudGuardada = solicitudRepository.guardar(solicitud);

        log.info("Solicitud de prestamo registrada id={} documento={} tipoPrestamo={} estado={}",
                solicitudGuardada.id(),
                enmascararDocumento(solicitudGuardada.documentoIdentidad()),
                solicitudGuardada.tipoPrestamo().codigo(),
                solicitudGuardada.estado());

        publicarEvento(solicitudGuardada);

        return SolicitudCreadaResponse.desde(solicitudGuardada);
    }

    private void publicarEvento(SolicitudPrestamo solicitud) {
        try {
            solicitudEventPublisher.publicarSolicitudRegistrada(solicitud);
        } catch (RuntimeException ex) {
            // La publicacion del evento no debe revertir una solicitud ya persistida.
            log.warn("No fue posible publicar el evento de la solicitud id={}: {}",
                    solicitud.id(), ex.getMessage());
        }
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
