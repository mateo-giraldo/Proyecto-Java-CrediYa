package com.crediya.solicitudes.domain.service;

import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.exception.ClienteNoEncontradoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.RolUsuario;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Reglas de negocio transversales al registro de una solicitud de prestamo.
 */
public class ReglasSolicitudDomainService {

    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("^[0-9]{6,12}$");
    private static final BigDecimal MONTO_MINIMO = BigDecimal.ONE;
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("1000000000");
    private static final int PLAZO_MINIMO_MESES = 1;
    private static final int PLAZO_MAXIMO_MESES = 360;

    /**
     * HU3: solo un cliente (rol SOLICITANTE) puede crear solicitudes.
     */
    public void validarRolCliente(UsuarioAutenticado usuarioAutenticado) {
        if (usuarioAutenticado == null
                || usuarioAutenticado.rol() != RolUsuario.SOLICITANTE) {
            throw new AccesoDenegadoException(
                    "Solo los clientes pueden registrar solicitudes de prestamo");
        }
    }

    /**
     * HU4: solo un asesor puede consultar las solicitudes que requieren su
     * revision. El controlador refuerza la regla con {@code @PreAuthorize};
     * aqui se valida de nuevo para no depender de una sola capa.
     */
    public void validarRolAsesor(UsuarioAutenticado usuarioAutenticado) {
        if (usuarioAutenticado == null
                || usuarioAutenticado.rol() != RolUsuario.ASESOR) {
            throw new AccesoDenegadoException(
                    "Solo un asesor puede consultar las solicitudes pendientes de revision");
        }
    }

    /**
     * HU3: el documento de la solicitud debe ser el mismo del usuario autenticado.
     * No se confia en el documento enviado en el cuerpo sin cotejarlo con el JWT.
     */
    public void validarSolicitudPropia(UsuarioAutenticado usuarioAutenticado,
                                       String documentoIdentidad) {
        if (usuarioAutenticado == null
                || usuarioAutenticado.documentoIdentidad() == null
                || !usuarioAutenticado.documentoIdentidad().equals(documentoIdentidad)) {
            throw new AccesoDenegadoException(
                    "Solo puede registrar solicitudes de prestamo para su propio documento de identidad");
        }
    }

    public void validarDatosSolicitud(String documentoIdentidad, BigDecimal monto, Integer plazoMeses) {
        if (documentoIdentidad == null || documentoIdentidad.isBlank()) {
            throw new SolicitudInvalidaException("El documento de identidad del cliente es obligatorio");
        }
        if (!PATRON_DOCUMENTO.matcher(documentoIdentidad).matches()) {
            throw new SolicitudInvalidaException(
                    "El documento de identidad debe contener entre 6 y 12 digitos numericos");
        }
        if (monto == null) {
            throw new SolicitudInvalidaException("El monto solicitado es obligatorio");
        }
        if (monto.compareTo(MONTO_MINIMO) < 0) {
            throw new SolicitudInvalidaException("El monto solicitado debe ser mayor que cero");
        }
        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            throw new SolicitudInvalidaException(
                    "El monto solicitado no puede superar " + MONTO_MAXIMO.toPlainString());
        }
        if (plazoMeses == null) {
            throw new SolicitudInvalidaException("El plazo deseado es obligatorio");
        }
        if (plazoMeses < PLAZO_MINIMO_MESES || plazoMeses > PLAZO_MAXIMO_MESES) {
            throw new SolicitudInvalidaException(
                    "El plazo debe estar entre " + PLAZO_MINIMO_MESES + " y "
                            + PLAZO_MAXIMO_MESES + " meses");
        }
    }

    public void validarClienteActivo(String documentoIdentidad, boolean existeCliente) {
        if (!existeCliente) {
            throw new ClienteNoEncontradoException(documentoIdentidad);
        }
    }

    public void validarTipoPrestamoDisponible(TipoPrestamo tipoPrestamo) {
        if (tipoPrestamo == null || !tipoPrestamo.activo()) {
            String identificador = tipoPrestamo == null ? "desconocido" : tipoPrestamo.codigo();
            throw new TipoPrestamoNoExisteException(identificador);
        }
    }
}
