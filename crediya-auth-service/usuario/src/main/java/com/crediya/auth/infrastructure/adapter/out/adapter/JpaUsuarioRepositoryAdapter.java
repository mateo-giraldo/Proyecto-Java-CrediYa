package com.crediya.auth.infrastructure.adapter.out.adapter;

import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DocumentoDuplicadoException;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.port.out.UsuarioRepositoryPort;
import com.crediya.auth.infrastructure.adapter.out.mapper.UsuarioPersistenceMapper;
import com.crediya.auth.infrastructure.adapter.out.persistence.entity.UsuarioEntity;
import com.crediya.auth.infrastructure.adapter.out.repository.SpringDataUsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Implementacion del puerto de persistencia usando JPA.
 *
 * <p>{@code saveAndFlush} fuerza a la base de datos a validar las restricciones
 * dentro de la transaccion, lo que nos permite convertir una condicion de
 * carrera (dos registros con el mismo correo o documento a la vez) en un 409
 * controlado.</p>
 */
@Repository
public class JpaUsuarioRepositoryAdapter implements UsuarioRepositoryPort {

    private static final Logger log = LoggerFactory.getLogger(JpaUsuarioRepositoryAdapter.class);

    private final SpringDataUsuarioRepository springDataUsuarioRepository;

    public JpaUsuarioRepositoryAdapter(SpringDataUsuarioRepository springDataUsuarioRepository) {
        this.springDataUsuarioRepository = springDataUsuarioRepository;
    }

    @Override
    public boolean existePorCorreoElectronico(String correoElectronico) {
        return springDataUsuarioRepository.existsByCorreoElectronico(correoElectronico);
    }

    @Override
    public boolean existePorDocumentoIdentidad(String documentoIdentidad) {
        return springDataUsuarioRepository.existsByDocumentoIdentidad(documentoIdentidad);
    }

    @Override
    public Optional<Usuario> buscarPorCorreoElectronico(String correoElectronico) {
        return springDataUsuarioRepository.findByCorreoElectronico(correoElectronico)
                .map(UsuarioPersistenceMapper::aDominio);
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        try {
            UsuarioEntity entity = UsuarioPersistenceMapper.aEntity(usuario);
            UsuarioEntity entityGuardada = springDataUsuarioRepository.saveAndFlush(entity);
            log.debug("Usuario persistido con id={}", entityGuardada.getId());
            return UsuarioPersistenceMapper.aDominio(entityGuardada);
        } catch (DataIntegrityViolationException ex) {
            String detalle = ex.getMostSpecificCause().getMessage();
            log.warn("La base de datos rechazo el usuario por un dato duplicado: {}", detalle);

            if (detalle != null && detalle.toLowerCase().contains("documento")) {
                throw new DocumentoDuplicadoException(usuario.documentoIdentidad());
            }
            throw new CorreoDuplicadoException(usuario.correoElectronico());
        }
    }
}
