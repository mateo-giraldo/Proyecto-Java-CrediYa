package com.crediya.auth.infrastructure.adapter.out.repository;

import com.crediya.auth.infrastructure.adapter.out.persistence.entity.UsuarioEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repositorio de Spring Data JPA.
 *
 * <p>Spring genera la implementacion automaticamente. El dominio no ve esta
 * interfaz: la usa el adaptador {@code JpaUsuarioRepositoryAdapter}.</p>
 */
public interface SpringDataUsuarioRepository extends JpaRepository<UsuarioEntity, Long> {

    boolean existsByCorreoElectronico(String correoElectronico);

    boolean existsByDocumentoIdentidad(String documentoIdentidad);

    Optional<UsuarioEntity> findByCorreoElectronico(String correoElectronico);
}
