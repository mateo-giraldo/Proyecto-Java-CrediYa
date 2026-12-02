package com.crediya.solicitudes.infrastructure.adapter.in.web.mapper;

import com.crediya.solicitudes.application.command.CrearSolicitudCommand;
import com.crediya.solicitudes.application.dto.SolicitudFiltroRequest;
import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.infrastructure.adapter.in.web.dto.CrearSolicitudRequest;
import org.springframework.stereotype.Component;

@Component
public class SolicitudWebMapper {

    public CrearSolicitudCommand aCommand(CrearSolicitudRequest request) {
        return new CrearSolicitudCommand(
                limpiar(request.documentoIdentidad()),
                request.monto(),
                request.plazoMeses(),
                limpiar(request.tipoPrestamo())
        );
    }

    public ListarSolicitudesQuery aQuery(SolicitudFiltroRequest filtro) {
        return ListarSolicitudesQuery.desde(filtro);
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
