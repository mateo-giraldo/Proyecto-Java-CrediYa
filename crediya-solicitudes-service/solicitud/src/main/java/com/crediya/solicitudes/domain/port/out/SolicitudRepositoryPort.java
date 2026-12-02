package com.crediya.solicitudes.domain.port.out;

import com.crediya.solicitudes.domain.model.FiltroSolicitudesRevision;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;

import java.util.Collection;
import java.util.List;

public interface SolicitudRepositoryPort {

    SolicitudPrestamo guardar(SolicitudPrestamo solicitud);

    /**
     * Lista, de forma paginada y filtrable, las solicitudes que requieren la
     * revision de un asesor. La deuda mensual se completa despues en la capa de
     * aplicacion con {@link #listarAprobadasPorDocumentos(Collection)}.
     */
    PaginaSolicitudes<SolicitudRevisionDetalle> listarParaRevision(FiltroSolicitudesRevision filtro);

    /**
     * Recupera las solicitudes aprobadas de los documentos indicados en una
     * sola consulta para calcular su deuda mensual sin N+1 consultas.
     */
    List<SolicitudPrestamo> listarAprobadasPorDocumentos(Collection<String> documentosIdentidad);
}
