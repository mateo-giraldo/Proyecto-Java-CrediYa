package com.crediya.auth.domain.model;

/**
 * Roles disponibles dentro del sistema CrediYa.
 *
 * <p>{@link #SOLICITANTE} representa al cliente: es el unico rol que puede
 * registrar solicitudes de prestamo. {@link #ASESOR} y {@link #ADMINISTRADOR}
 * pueden registrar nuevos usuarios.</p>
 */
public enum Rol {
    SOLICITANTE,
    ASESOR,
    ADMINISTRADOR;

    public boolean puedeRegistrarUsuarios() {
        return this == ASESOR || this == ADMINISTRADOR;
    }

    public boolean esCliente() {
        return this == SOLICITANTE;
    }
}
