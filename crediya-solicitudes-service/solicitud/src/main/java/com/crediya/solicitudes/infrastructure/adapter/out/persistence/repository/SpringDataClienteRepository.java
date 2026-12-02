package com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository;

import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SpringDataClienteRepository extends JpaRepository<ClienteEntity, Long> {

    boolean existsByDocumentoIdentidadAndActivoTrue(String documentoIdentidad);

    List<ClienteEntity> findByDocumentoIdentidadIn(Collection<String> documentosIdentidad);
}
