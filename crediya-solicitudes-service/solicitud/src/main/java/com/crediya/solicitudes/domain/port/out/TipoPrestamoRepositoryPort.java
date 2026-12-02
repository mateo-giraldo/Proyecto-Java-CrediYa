package com.crediya.solicitudes.domain.port.out;

import com.crediya.solicitudes.domain.model.TipoPrestamo;

import java.util.Optional;

public interface TipoPrestamoRepositoryPort {

    /**
     * Busca un tipo de prestamo por su codigo de negocio o por su identificador numerico.
     */
    Optional<TipoPrestamo> buscarPorIdentificador(String identificador);
}
