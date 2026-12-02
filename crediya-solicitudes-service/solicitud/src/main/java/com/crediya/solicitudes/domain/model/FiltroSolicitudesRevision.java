package com.crediya.solicitudes.domain.model;

import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;

import java.util.regex.Pattern;

/**
 * Filtros y paginacion para el listado de solicitudes que requieren revision.
 *
 * <p>Las reglas de paginacion viven en el dominio para que cualquier adaptador
 * (web, mensajeria, CLI) obtenga el mismo comportamiento.</p>
 */
public record FiltroSolicitudesRevision(
        EstadoSolicitud estado,
        String tipoPrestamo,
        String documentoIdentidad,
        int pagina,
        int tamanio
) {

    public static final int PAGINA_POR_DEFECTO = 0;
    public static final int TAMANIO_POR_DEFECTO = 10;
    public static final int TAMANIO_MAXIMO = 100;

    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("^[0-9]{6,12}$");

    public FiltroSolicitudesRevision {
        if (pagina < PAGINA_POR_DEFECTO) {
            throw new SolicitudInvalidaException("El numero de pagina no puede ser negativo");
        }
        if (tamanio < 1 || tamanio > TAMANIO_MAXIMO) {
            throw new SolicitudInvalidaException(
                    "El tamanio de pagina debe estar entre 1 y " + TAMANIO_MAXIMO);
        }

        tipoPrestamo = limpiar(tipoPrestamo);
        documentoIdentidad = limpiar(documentoIdentidad);

        if (documentoIdentidad != null && !PATRON_DOCUMENTO.matcher(documentoIdentidad).matches()) {
            throw new SolicitudInvalidaException(
                    "El documento de identidad debe contener entre 6 y 12 digitos numericos");
        }
    }

    private static String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }
}
