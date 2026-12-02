package com.crediya.auth.infrastructure.adapter.out.mapper;

import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.infrastructure.adapter.out.persistence.entity.UsuarioEntity;

/**
 * Convierte entre el modelo de dominio y la entidad JPA.
 * Se mantiene separado para que el dominio no dependa de JPA.
 */
public final class UsuarioPersistenceMapper {

    private UsuarioPersistenceMapper() {
    }

    public static UsuarioEntity aEntity(Usuario usuario) {
        return new UsuarioEntity(
                usuario.id(),
                usuario.nombres(),
                usuario.apellidos(),
                usuario.fechaNacimiento(),
                usuario.direccion(),
                usuario.telefono(),
                usuario.correoElectronico(),
                usuario.documentoIdentidad(),
                usuario.salarioBase(),
                usuario.claveHash(),
                usuario.rol()
        );
    }

    public static Usuario aDominio(UsuarioEntity entity) {
        return new Usuario(
                entity.getId(),
                entity.getNombres(),
                entity.getApellidos(),
                entity.getFechaNacimiento(),
                entity.getDireccion(),
                entity.getTelefono(),
                entity.getCorreoElectronico(),
                entity.getDocumentoIdentidad(),
                entity.getSalarioBase(),
                entity.getClaveHash(),
                entity.getRol()
        );
    }
}
