package com.crediya.solicitudes.domain.port.in;

import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;

/**
 * Puerto de entrada para listar las solicitudes que requieren revision manual.
 */
public interface ListarSolicitudesRevisionUseCase {

    /**
     * Devuelve una pagina de solicitudes en estado Pendiente de revision,
     * Rechazada o Revision manual, con los datos del solicitante y su deuda
     * mensual por solicitudes aprobadas.
     *
     * @param query               filtros y paginacion solicitados
     * @param usuarioAutenticado  asesor que realiza la consulta
     */
    PaginaSolicitudes<SolicitudRevisionDetalle> listar(
            ListarSolicitudesQuery query,
            UsuarioAutenticado usuarioAutenticado);
}
