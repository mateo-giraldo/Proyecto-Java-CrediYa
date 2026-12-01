package com.crediya.solicitudes.infrastructure.adapter.out.persistence.adapter;

import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.TipoPrestamoEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.mapper.SolicitudPersistenceMapper;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataSolicitudRepository;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataTipoPrestamoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Objects;

@Repository
public class JpaSolicitudRepositoryAdapter implements SolicitudRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(JpaSolicitudRepositoryAdapter.class);

    private final SpringDataSolicitudRepository springDataSolicitudRepository;
    private final SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository;

    public JpaSolicitudRepositoryAdapter(
            SpringDataSolicitudRepository springDataSolicitudRepository,
            SpringDataTipoPrestamoRepository springDataTipoPrestamoRepository
    ) {
        this.springDataSolicitudRepository = springDataSolicitudRepository;
        this.springDataTipoPrestamoRepository = springDataTipoPrestamoRepository;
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
}
