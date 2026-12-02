package com.crediya.solicitudes.application.service;

import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.FiltroSolicitudesRevision;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.domain.service.CalculoDeudaMensualDomainService;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Caso de uso de la HU4: listar las solicitudes que requieren la decision de un
 * asesor.
 *
 * <p>Orquesta: validar rol -> validar filtros -> consultar la pagina desde el
 * puerto de persistencia -> calcular la deuda mensual de las solicitudes ya
 * aprobadas -> devolver el modelo de dominio. El controlador solo se encarga de
 * traducir HTTP.</p>
 */
@Service
public class ListarSolicitudesRevisionService implements ListarSolicitudesRevisionUseCase {

    private static final Logger log = LoggerFactory.getLogger(ListarSolicitudesRevisionService.class);

    private final SolicitudRepositoryPort solicitudRepository;
    private final ReglasSolicitudDomainService reglasSolicitudDomainService;
    private final CalculoDeudaMensualDomainService calculoDeudaMensualDomainService;

    public ListarSolicitudesRevisionService(
            SolicitudRepositoryPort solicitudRepository,
            ReglasSolicitudDomainService reglasSolicitudDomainService,
            CalculoDeudaMensualDomainService calculoDeudaMensualDomainService
    ) {
        this.solicitudRepository = solicitudRepository;
        this.reglasSolicitudDomainService = reglasSolicitudDomainService;
        this.calculoDeudaMensualDomainService = calculoDeudaMensualDomainService;
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaSolicitudes<SolicitudRevisionDetalle> listar(
            ListarSolicitudesQuery query,
            UsuarioAutenticado usuarioAutenticado
    ) {
        reglasSolicitudDomainService.validarRolAsesor(usuarioAutenticado);

        if (query == null) {
            throw new SolicitudInvalidaException("Los filtros de la consulta son obligatorios");
        }

        validarEstadoFiltrado(query.estado());
        FiltroSolicitudesRevision filtro = query.aFiltroDominio();

        log.info("Consultando solicitudes para revision asesorId={} estado={} tipoPrestamo={} documento={} pagina={} tamanio={}",
                usuarioAutenticado.id(),
                query.estado(),
                filtro.tipoPrestamo(),
                enmascararDocumento(filtro.documentoIdentidad()),
                filtro.pagina(),
                filtro.tamanio());

        PaginaSolicitudes<SolicitudRevisionDetalle> pagina = solicitudRepository.listarParaRevision(filtro);

        if (pagina.vacia()) {
            log.info("Consulta de revision sin resultados asesorId={} total=0", usuarioAutenticado.id());
            return pagina;
        }

        Map<String, BigDecimal> deudasPorDocumento = calcularDeudas(pagina);
        List<SolicitudRevisionDetalle> contenidoConDeuda = pagina.contenido().stream()
                .map(detalle -> detalle.conDeudaTotalMensual(
                        deudasPorDocumento.getOrDefault(
                                detalle.solicitante().documentoIdentidad(),
                                BigDecimal.ZERO)))
                .toList();

        PaginaSolicitudes<SolicitudRevisionDetalle> respuesta = new PaginaSolicitudes<>(
                contenidoConDeuda,
                pagina.pagina(),
                pagina.tamanio(),
                pagina.totalElementos(),
                pagina.totalPaginas(),
                pagina.primera(),
                pagina.ultima()
        );

        log.info("Consulta de revision finalizada asesorId={} total={} pagina={} totalPaginas={}",
                usuarioAutenticado.id(),
                respuesta.totalElementos(),
                respuesta.pagina(),
                respuesta.totalPaginas());

        return respuesta;
    }

    private void validarEstadoFiltrado(EstadoSolicitud estado) {
        if (estado != null && !estado.requiereRevisionManual()) {
            throw new SolicitudInvalidaException(
                    "Solo se pueden consultar solicitudes en estado Pendiente de revision, Rechazada o Revision manual");
        }
    }

    private Map<String, BigDecimal> calcularDeudas(PaginaSolicitudes<SolicitudRevisionDetalle> pagina) {
        List<String> documentos = pagina.contenido().stream()
                .map(detalle -> detalle.solicitante().documentoIdentidad())
                .distinct()
                .toList();

        List<SolicitudPrestamo> solicitudesAprobadas =
                solicitudRepository.listarAprobadasPorDocumentos(documentos);

        return calculoDeudaMensualDomainService.calcularDeudaTotalMensualPorDocumento(solicitudesAprobadas);
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
