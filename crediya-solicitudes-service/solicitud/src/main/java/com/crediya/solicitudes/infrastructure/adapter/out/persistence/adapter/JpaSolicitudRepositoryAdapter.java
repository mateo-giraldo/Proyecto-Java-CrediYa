package com.crediya.solicitudes.infrastructure.adapter.out.persistence.adapter;

import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.DatosSolicitante;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.FiltroSolicitudesRevision;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.TipoPrestamoEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.mapper.SolicitudPersistenceMapper;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataClienteRepository;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataSolicitudRepository;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataTipoPrestamoRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class JpaSolicitudRepositoryAdapter implements SolicitudRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(JpaSolicitudRepositoryAdapter.class);

    private final SpringDataSolicitudRepository springDataSolicitudRepository;
    private final SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository;
    private final SpringDataClienteRepository springDataClienteRepository;

    public JpaSolicitudRepositoryAdapter(
            SpringDataSolicitudRepository springDataSolicitudRepository,
            SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository,
            SpringDataClienteRepository springDataClienteRepository
    ) {
        this.springDataSolicitudRepository = springDataSolicitudRepository;
        this.springDataTipoPrestamoRepository = springDataTipoPrestamoRepository;
        this.springDataClienteRepository = springDataClienteRepository;
    }

    @Override
    public SolicitudPrestamo guardar(SolicitudPrestamo solicitud) {
        Objects.requireNonNull(solicitud, "La solicitud es obligatoria");

        Long tipoPrestamoId = solicitud.tipoPrestamo().id();
        TipoPrestamoEntity tipoPrestamo = springDataTipoPrestamoRepository.findById(tipoPrestamoId)
                .orElseThrow(() -> new TipoPrestamoNoExisteException(
                        solicitud.tipoPrestamo().codigo()));

        SolicitudEntity entity = SolicitudPersistenceMapper.aEntity(solicitud, tipoPrestamo);

        try {
            SolicitudEntity entityGuardada = springDataSolicitudRepository.saveAndFlush(entity);
            log.debug("Solicitud persistida con id={}", entityGuardada.getId());
            return SolicitudPersistenceMapper.aDominio(entityGuardada);
        } catch (DataIntegrityViolationException ex) {
            log.warn("La base de datos rechazo la solicitud: {}", ex.getMostSpecificCause().getMessage());
            throw new SolicitudInvalidaException(
                    "No fue posible registrar la solicitud por un conflicto con los datos enviados");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public PaginaSolicitudes<SolicitudRevisionDetalle> listarParaRevision(
            FiltroSolicitudesRevision filtro) {
        Pageable paginacion = PageRequest.of(
                filtro.pagina(),
                filtro.tamanio(),
                Sort.by(Sort.Order.desc("fechaSolicitud"), Sort.Order.desc("id")));

        Page<SolicitudEntity> pagina = springDataSolicitudRepository.findAll(
                especificacionDeRevision(filtro), paginacion);

        Map<String, ClienteEntity> clientes = buscarClientes(pagina.getContent());
        List<SolicitudRevisionDetalle> contenido = pagina.getContent().stream()
                .map(solicitud -> aDetalleRevision(
                        solicitud,
                        clientes.get(solicitud.getDocumentoIdentidad())))
                .toList();

        log.debug("Consulta de revision ejecutada pagina={} tamanio={} encontrados={} total={}",
                pagina.getNumber(), pagina.getSize(), contenido.size(), pagina.getTotalElements());

        return new PaginaSolicitudes<>(
                contenido,
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<SolicitudPrestamo> listarAprobadasPorDocumentos(
            Collection<String> documentosIdentidad) {
        if (documentosIdentidad == null || documentosIdentidad.isEmpty()) {
            return List.of();
        }

        return springDataSolicitudRepository
                .findByDocumentoIdentidadInAndEstado(documentosIdentidad, EstadoSolicitud.APROBADA)
                .stream()
                .map(SolicitudPersistenceMapper::aDominio)
                .toList();
    }

    private Specification<SolicitudEntity> especificacionDeRevision(
            FiltroSolicitudesRevision filtro) {
        return (root, query, cb) -> {
            List<Predicate> condiciones = new ArrayList<>();
            condiciones.add(root.get("estado").in(EstadoSolicitud.ESTADOS_PARA_REVISION));

            if (filtro.estado() != null) {
                condiciones.add(cb.equal(root.get("estado"), filtro.estado()));
            }
            if (filtro.tipoPrestamo() != null) {
                condiciones.add(cb.equal(
                        cb.upper(root.get("tipoPrestamo").get("codigo")),
                        filtro.tipoPrestamo().toUpperCase(Locale.ROOT)));
            }
            if (filtro.documentoIdentidad() != null) {
                condiciones.add(cb.equal(
                        root.get("documentoIdentidad"), filtro.documentoIdentidad()));
            }

            return cb.and(condiciones.toArray(new Predicate[0]));
        };
    }

    private Map<String, ClienteEntity> buscarClientes(List<SolicitudEntity> solicitudes) {
        List<String> documentos = solicitudes.stream()
                .map(SolicitudEntity::getDocumentoIdentidad)
                .distinct()
                .toList();

        if (documentos.isEmpty()) {
            return Map.of();
        }

        return springDataClienteRepository.findByDocumentoIdentidadIn(documentos).stream()
                .collect(Collectors.toMap(
                        ClienteEntity::getDocumentoIdentidad,
                        Function.identity(),
                        (primero, segundo) -> primero,
                        LinkedHashMap::new));
    }

    private SolicitudRevisionDetalle aDetalleRevision(
            SolicitudEntity solicitud,
            ClienteEntity cliente) {
        TipoPrestamoEntity tipoPrestamo = solicitud.getTipoPrestamo();

        return new SolicitudRevisionDetalle(
                solicitud.getId(),
                solicitud.getMonto(),
                solicitud.getPlazoMeses(),
                aDatosSolicitante(solicitud.getDocumentoIdentidad(), cliente),
                tipoPrestamo.getCodigo(),
                tipoPrestamo.getNombre(),
                tipoPrestamo.getTasaInteresAnual(),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud(),
                BigDecimal.ZERO
        );
    }

    private DatosSolicitante aDatosSolicitante(String documentoIdentidad, ClienteEntity cliente) {
        if (cliente == null) {
            log.warn("No se encontro el cliente documento={} para el listado de revision",
                    enmascararDocumento(documentoIdentidad));
            return new DatosSolicitante(documentoIdentidad, "No disponible", null, BigDecimal.ZERO);
        }

        String nombreCompleto = (cliente.getNombres() + " " + cliente.getApellidos()).trim();
        return new DatosSolicitante(
                documentoIdentidad,
                nombreCompleto,
                cliente.getCorreoElectronico(),
                cliente.getSalarioBase());
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
