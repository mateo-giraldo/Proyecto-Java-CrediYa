package com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository;

import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataSolicitudRepository extends JpaRepository<SolicitudEntity, Long> {
}
