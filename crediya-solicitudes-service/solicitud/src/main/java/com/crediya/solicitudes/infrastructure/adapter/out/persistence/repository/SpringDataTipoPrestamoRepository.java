package com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository;

import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.TipoPrestamoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataTipoPrestamoRepository extends JpaRepository<TipoPrestamoEntity, Long> {

    Optional<TipoPrestamoEntity> findByCodigoIgnoreCase(String codigo);
}
