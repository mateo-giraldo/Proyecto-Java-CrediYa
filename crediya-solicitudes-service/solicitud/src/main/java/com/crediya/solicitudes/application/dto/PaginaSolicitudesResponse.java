package com.crediya.solicitudes.application.dto;

import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;

import java.util.List;

/**
 * Respuesta paginada del listado de solicitudes para revision.
 */
public record PaginaSolicitudesResponse(
        List<SolicitudRevisionResponse> contenido,
        int pagina,
        int tamanio,
        long totalElementos,
        int totalPaginas,
        boolean primera,
        boolean ultima
) {

    public static PaginaSolicitudesResponse desde(PaginaSolicitudes<SolicitudRevisionDetalle> pagina) {
        List<SolicitudRevisionResponse> contenido = pagina.contenido().stream()
                .map(SolicitudRevisionResponse::desde)
                .toList();

        return new PaginaSolicitudesResponse(
                contenido,
                pagina.pagina(),
                pagina.tamanio(),
                pagina.totalElementos(),
                pagina.totalPaginas(),
                pagina.primera(),
                pagina.ultima()
        );
    }
}
