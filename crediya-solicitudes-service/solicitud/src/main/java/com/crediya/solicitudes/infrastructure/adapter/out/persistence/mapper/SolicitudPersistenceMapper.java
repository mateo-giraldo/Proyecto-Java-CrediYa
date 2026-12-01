package com.crediya.solicitudes.infrastructure.adapter.out.persistence.mapper;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.TipoPrestamoEntity;

public final class SolicitudPersistenceMapper {

    private SolicitudPersistenceMapper() {
    }

    public static SolicitudEntity aEntity(SolicitudPrestamo solicitud, TipoPrestamoEntity tipoPrestamo) {
        return new SolicitudEntity(
                solicitud.id(),
                solicitud.documentoIdentidad(),
                solicitud.monto(),
                solicitud.plazoMeses(),
                tipoPrestamo,
                solicitud.estado(),
                solicitud.fechaSolicitud()
        );
    }

    public static SolicitudPrestamo aDominio(SolicitudEntity solicitud) {
        return new SolicitudPrestamo(
                solicitud.getId(),
                solicitud.getDocumentoIdentidad(),
                solicitud.getMonto(),
                solicitud.getPlazoMeses(),
                aDominio(solicitud.getTipoPrestamo()),
                solicitud.getEstado(),
                solicitud.getFechaSolicitud()
        );
    }

    public static TipoPrestamo aDominio(TipoPrestamoEntity tipoPrestamo) {
        return new TipoPrestamo(
                tipoPrestamo.getId(),
                tipoPrestamo.getCodigo(),
                tipoPrestamo.getNombre(),
                tipoPrestamo.getTasaInteresAnual(),
                tipoPrestamo.getMontoMinimo(),
                tipoPrestamo.getMontoMaximo(),
                tipoPrestamo.getPlazoMinimoMeses(),
                tipoPrestamo.getPlazoMaximoMeses(),
                tipoPrestamo.isActivo()
        );
    }
}
