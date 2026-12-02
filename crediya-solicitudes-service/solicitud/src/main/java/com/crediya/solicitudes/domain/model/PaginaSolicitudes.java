package com.crediya.solicitudes.domain.model;

import java.util.List;

/**
 * Pagina de resultados del dominio.
 *
 * <p>No depende de {@code org.springframework.data.domain.Page}: la
 * infraestructura adapta su paginacion a este modelo.</p>
 */
public record PaginaSolicitudes<T>(
        List<T> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {

    public PaginaSolicitudes {
        contenido = contenido == null ? List.of() : List.copyOf(contenido);
        if (pagina < 0) {
            throw new IllegalArgumentException("La pagina no puede ser negativa");
        }
        if (tamanio < 1) {
            throw new IllegalArgumentException("El tamanio de pagina debe ser mayor que cero");
        }
        if (totalElementos < 0) {
            throw new IllegalArgumentException("El total de elementos no puede ser negativo");
        }
        if (totalPaginas < 0) {
            throw new IllegalArgumentException("El total de paginas no puede ser negativo");
        }
    }

    public boolean vacia() {
        return contenido.isEmpty();
    }
}
