package com.crediya.solicitudes.application.dto;

/**
 * Filtros recibidos desde el adaptador web para el listado de revision.
 *
 * <p>Los valores son opcionales: {@code null} significa "sin filtro". La
 * validacion y conversion al dominio las realiza {@code ListarSolicitudesQuery}.</p>
 */
public record SolicitudFiltroRequest(
        String estado,
        String tipoPrestamo,
        String documentoIdentidad,
        Integer pagina,
        Integer tamanio
) {
}
