package com.crediya.auth.domain.service;

import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.exception.DocumentoDuplicadoException;
import com.crediya.auth.domain.model.Usuario;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Reglas de negocio de validacion de usuarios.
 *
 * <p>Es una clase Java pura: no tiene anotaciones de Spring. Se registra como
 * bean en {@code BeanConfig}. Asi el dominio se puede probar sin levantar el
 * framework.</p>
 */
public class ValidacionUsuarioDomainService {

    private static final Pattern PATRON_CORREO =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_DOCUMENTO = Pattern.compile("^[0-9]{6,12}$");
    private static final Pattern PATRON_LETRA = Pattern.compile(".*[A-Za-z].*");
    private static final Pattern PATRON_DIGITO = Pattern.compile(".*[0-9].*");

    private static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    private static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");

    private static final int LONGITUD_MAXIMA_NOMBRES = 100;
    private static final int LONGITUD_MAXIMA_APELLIDOS = 100;
    private static final int LONGITUD_MAXIMA_DIRECCION = 255;
    private static final int LONGITUD_MAXIMA_TELEFONO = 30;
    private static final int LONGITUD_MAXIMA_CORREO = 150;
    private static final int LONGITUD_MINIMA_CLAVE = 8;
    private static final int LONGITUD_MAXIMA_CLAVE = 72;

    /**
     * Valida todas las reglas de negocio del usuario.
     *
     * @throws DatoInvalidoException si algun dato no cumple las reglas.
     */
    public void validar(Usuario usuario) {
        if (usuario == null) {
            throw new DatoInvalidoException("El usuario es obligatorio");
        }

        validarTextoObligatorio(usuario.nombres(), "nombres", LONGITUD_MAXIMA_NOMBRES);
        validarTextoObligatorio(usuario.apellidos(), "apellidos", LONGITUD_MAXIMA_APELLIDOS);
        validarTextoOpcional(usuario.direccion(), "direccion", LONGITUD_MAXIMA_DIRECCION);
        validarTextoOpcional(usuario.telefono(), "telefono", LONGITUD_MAXIMA_TELEFONO);
        validarCorreo(usuario.correoElectronico());
        validarDocumento(usuario.documentoIdentidad());
        validarSalario(usuario.salarioBase());
        validarFechaNacimiento(usuario.fechaNacimiento());
    }

    /**
     * Valida la clave en texto plano antes de cifrarla.
     *
     * <p>Politica minima: entre 8 y 72 caracteres, con al menos una letra y
     * un digito. No se guarda ni se registra en logs.</p>
     */
    public void validarClave(String clave) {
        if (clave == null || clave.isBlank()) {
            throw new DatoInvalidoException("El campo 'clave' es obligatorio");
        }
        if (clave.length() < LONGITUD_MINIMA_CLAVE) {
            throw new DatoInvalidoException(
                    "El campo 'clave' debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres");
        }
        if (clave.length() > LONGITUD_MAXIMA_CLAVE) {
            throw new DatoInvalidoException(
                    "El campo 'clave' no puede superar " + LONGITUD_MAXIMA_CLAVE + " caracteres");
        }
        if (!PATRON_LETRA.matcher(clave).matches() || !PATRON_DIGITO.matcher(clave).matches()) {
            throw new DatoInvalidoException(
                    "El campo 'clave' debe contener al menos una letra y un numero");
        }
    }

    /**
     * Valida que el correo no este registrado previamente.
     *
     * @param correoElectronico correo a validar
     * @param yaExiste          resultado de consultar el repositorio
     */
    public void validarCorreoNoRegistrado(String correoElectronico, boolean yaExiste) {
        if (yaExiste) {
            throw new CorreoDuplicadoException(correoElectronico);
        }
    }

    /**
     * Valida que el documento no este registrado previamente.
     */
    public void validarDocumentoNoRegistrado(String documentoIdentidad, boolean yaExiste) {
        if (yaExiste) {
            throw new DocumentoDuplicadoException(documentoIdentidad);
        }
    }

    private void validarTextoObligatorio(String valor, String campo, int longitudMaxima) {
        if (valor == null || valor.isBlank()) {
            throw new DatoInvalidoException("El campo '" + campo + "' es obligatorio");
        }
        if (valor.length() > longitudMaxima) {
            throw new DatoInvalidoException(
                    "El campo '" + campo + "' no puede superar " + longitudMaxima + " caracteres");
        }
    }

    private void validarTextoOpcional(String valor, String campo, int longitudMaxima) {
        if (valor != null && valor.length() > longitudMaxima) {
            throw new DatoInvalidoException(
                    "El campo '" + campo + "' no puede superar " + longitudMaxima + " caracteres");
        }
    }

    private void validarCorreo(String correoElectronico) {
        validarTextoObligatorio(correoElectronico, "correo_electronico", LONGITUD_MAXIMA_CORREO);
        if (!PATRON_CORREO.matcher(correoElectronico).matches()) {
            throw new DatoInvalidoException(
                    "El campo 'correo_electronico' no tiene un formato valido");
        }
    }

    private void validarDocumento(String documentoIdentidad) {
        if (documentoIdentidad == null || documentoIdentidad.isBlank()) {
            throw new DatoInvalidoException("El campo 'documento_identidad' es obligatorio");
        }
        if (!PATRON_DOCUMENTO.matcher(documentoIdentidad).matches()) {
            throw new DatoInvalidoException(
                    "El campo 'documento_identidad' debe contener entre 6 y 12 digitos numericos");
        }
    }

    private void validarSalario(BigDecimal salarioBase) {
        if (salarioBase == null) {
            throw new DatoInvalidoException("El campo 'salario_base' es obligatorio");
        }
        if (salarioBase.compareTo(SALARIO_MINIMO) < 0) {
            throw new DatoInvalidoException("El campo 'salario_base' no puede ser negativo");
        }
        if (salarioBase.compareTo(SALARIO_MAXIMO) > 0) {
            throw new DatoInvalidoException(
                    "El campo 'salario_base' no puede superar " + SALARIO_MAXIMO);
        }
    }

    private void validarFechaNacimiento(LocalDate fechaNacimiento) {
        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            throw new DatoInvalidoException(
                    "El campo 'fecha_nacimiento' no puede ser una fecha futura");
        }
    }
}
