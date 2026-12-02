package com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository;

import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;

public interface SpringDataSolicitudRepository
        extends JpaRepository<SolicitudEntity, Long>, JpaSpecificationExecutor<SolicitudEntity> {

    @EntityGraph(attributePaths = "tipoPrestamo")
    List<SolicitudEntity> findByDocumentoIdentidadInAndEstado(
            Collection<String> documentosIdentidad,
            EstadoSolicitud estado);
}
