package com.crediya.solicitudes.application.query;

import com.crediya.solicitudes.application.dto.SolicitudFiltroRequest;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.FiltroSolicitudesRevision;

import java.text.Normalizer;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Consulta de aplicacion para listar solicitudes que requieren revision.
 *
 * <p>Normaliza los filtros y traduce los errores de formato a una excepcion de
 * negocio, de modo que el consumidor de la API nunca reciba un mensaje tecnico.</p>
 */
public record ListarSolicitudesQuery(
        EstadoSolicitud estado,
        String tipoPrestamo,
        String documentoIdentidad,
        int pagina,
        int tamanio
) {

    public static ListarSolicitudesQuery desde(SolicitudFiltroRequest filtro) {
        if (filtro == null) {
            return new ListarSolicitudesQuery(
                    null, null, null,
                    FiltroSolicitudesRevision.PAGINA_POR_DEFECTO,
                    FiltroSolicitudesRevision.TAMANIO_POR_DEFECTO);
        }

        return new ListarSolicitudesQuery(
                parsearEstado(filtro.estado()),
                limpiar(filtro.tipoPrestamo()),
                limpiar(filtro.documentoIdentidad()),
                filtro.pagina() == null
                        ? FiltroSolicitudesRevision.PAGINA_POR_DEFECTO
                        : filtro.pagina(),
                filtro.tamanio() == null
                        ? FiltroSolicitudesRevision.TAMANIO_POR_DEFECTO
                        : filtro.tamanio()
        );
    }

    /**
     * Convierte el filtro de aplicacion al modelo de dominio.
     */
    public FiltroSolicitudesRevision aFiltroDominio() {
        return new FiltroSolicitudesRevision(estado, tipoPrestamo, documentoIdentidad, pagina, tamanio);
    }

    private static EstadoSolicitud parsearEstado(String valor) {
        String limpio = limpiar(valor);
        if (limpio == null) {
            return null;
        }

        EstadoSolicitud estado = buscarEstado(limpio);
        if (estado == null || !estado.requiereRevisionManual()) {
            throw new SolicitudInvalidaException(
                    "El estado '" + valor + "' no es valido. Estados permitidos: " + estadosPermitidos());
        }
        return estado;
    }

    /**
     * Acepta tanto el nombre tecnico del enum como su descripcion legible
     * ("Pendiente de revisión"), sin distinguir mayusculas ni tildes.
     */
    private static EstadoSolicitud buscarEstado(String valor) {
        String normalizado = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s-]+", "_");

        try {
            return EstadoSolicitud.valueOf(normalizado);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static String estadosPermitidos() {
        return EstadoSolicitud.ESTADOS_PARA_REVISION.stream()
                .map(Enum::name)
                .collect(Collectors.joining(", "));
    }

    private static String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
