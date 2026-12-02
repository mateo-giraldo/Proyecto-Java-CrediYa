package com.crediya.solicitudes.infrastructure.adapter.in.web.security;

import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Obtiene el {@link UsuarioAutenticado} que el filtro JWT dejo en el contexto
 * de Spring Security. Centralizar esta lectura evita que cada controlador
 * conozca los detalles de la seguridad.
 */
@Component
public class UsuarioAutenticadoProvider {

    public UsuarioAutenticado obtener() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion == null
                || !autenticacion.isAuthenticated()
                || !(autenticacion.getPrincipal() instanceof UsuarioAutenticado usuario)) {
            throw new AccesoDenegadoException("No fue posible identificar al usuario autenticado");
        }
        return usuario;
    }
}
