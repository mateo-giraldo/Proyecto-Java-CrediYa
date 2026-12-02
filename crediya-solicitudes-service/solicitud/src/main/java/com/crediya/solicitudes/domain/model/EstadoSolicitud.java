package com.crediya.solicitudes.domain.model;

import java.util.List;

/**
 * Estados por los que pasa una solicitud de prestamo dentro del flujo de CrediYa.
 *
 * <p>Los estados {@link #PENDIENTE_DE_REVISION}, {@link #RECHAZADA} y
 * {@link #REVISION_MANUAL} son los que requieren la decision de un asesor.
 * {@link #APROBADA} se conserva para calcular la deuda mensual del solicitante.</p>
 */
public enum EstadoSolicitud {

    PENDIENTE_DE_REVISION("Pendiente de revisión"),
    RECHAZADA("Rechazada"),
    REVISION_MANUAL("Revisión manual"),
    APROBADA("Aprobada");

    /**
     * Estados que un asesor debe revisar. Se expone como lista inmutable para
     * que no pueda modificarse desde fuera del dominio.
     */
    public static final List<EstadoSolicitud> ESTADOS_PARA_REVISION = List.of(
            PENDIENTE_DE_REVISION,
            RECHAZADA,
            REVISION_MANUAL
    );

    private final String descripcion;

    EstadoSolicitud(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Indica si el estado requiere la decision de un asesor.
     */
    public boolean requiereRevisionManual() {
        return ESTADOS_PARA_REVISION.contains(this);
    }
}
