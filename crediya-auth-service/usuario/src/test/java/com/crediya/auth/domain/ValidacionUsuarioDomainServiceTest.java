package com.crediya.auth.domain;

import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.exception.DocumentoDuplicadoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.service.ValidacionUsuarioDomainService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidacionUsuarioDomainServiceTest {

    private static final String HASH = "$2a$12$hashDePruebaSuficientementeLargoParaNoSerVacio";

    private final ValidacionUsuarioDomainService validacion = new ValidacionUsuarioDomainService();

    private Usuario usuarioValido() {
        return new Usuario(
                null,
                "Ana Maria",
                "Perez Gomez",
                LocalDate.of(1990, 5, 10),
                "Calle 10 # 20-30",
                "3001234567",
                "ana.perez@correo.com",
                "1234567890",
                new BigDecimal("2500000.00"),
                HASH,
                Rol.SOLICITANTE
        );
    }

    @Test
    void unUsuarioValidoNoLanzaExcepcion() {
        assertDoesNotThrow(() -> validacion.validar(usuarioValido()));
    }

    @Test
    void rechazaNombresVacios() {
        Usuario usuario = new Usuario(null, "  ", "Perez", null, null, null,
                "ana@correo.com", "1234567890", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("nombres");
    }

    @Test
    void rechazaApellidosNulos() {
        Usuario usuario = new Usuario(null, "Ana", null, null, null, null,
                "ana@correo.com", "1234567890", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("apellidos");
    }

    @Test
    void rechazaCorreoConFormatoInvalido() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "correo-invalido", "1234567890", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("correo_electronico");
    }

    @Test
    void rechazaDocumentoEnBlancoOConFormatoInvalido() {
        Usuario sinDocumento = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", "   ", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(sinDocumento));
        assertThat(ex.getMessage()).contains("documento_identidad");
    }

    @Test
    void rechazaDocumentoConLetras() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", "ABC123", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("documento_identidad");
    }

    @Test
    void rechazaSalarioNegativo() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", "1234567890", new BigDecimal("-1"), HASH, Rol.SOLICITANTE);

        assertThrows(DatoInvalidoException.class, () -> validacion.validar(usuario));
    }

    @Test
    void rechazaSalarioMayorAlMaximo() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", "1234567890", new BigDecimal("15000001"), HASH, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("salario_base");
    }

    @Test
    void aceptaSalarioEnElLimiteSuperior() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", "1234567890", new BigDecimal("15000000"), HASH, Rol.SOLICITANTE);

        assertDoesNotThrow(() -> validacion.validar(usuario));
    }

    @Test
    void rechazaFechaDeNacimientoFutura() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", LocalDate.now().plusDays(1),
                null, null, "ana@correo.com", "1234567890", BigDecimal.TEN, HASH, Rol.SOLICITANTE);

        assertThrows(DatoInvalidoException.class, () -> validacion.validar(usuario));
    }

    @Test
    void rechazaCorreoYaRegistrado() {
        CorreoDuplicadoException ex = assertThrows(CorreoDuplicadoException.class,
                () -> validacion.validarCorreoNoRegistrado("ana@correo.com", true));

        assertThat(ex.getMessage()).contains("ana@correo.com");
    }

    @Test
    void aceptaCorreoNoRegistrado() {
        assertDoesNotThrow(() -> validacion.validarCorreoNoRegistrado("ana@correo.com", false));
    }

    @Test
    void rechazaDocumentoYaRegistrado() {
        DocumentoDuplicadoException ex = assertThrows(DocumentoDuplicadoException.class,
                () -> validacion.validarDocumentoNoRegistrado("1234567890", true));

        assertThat(ex.getMessage()).contains("1234567890");
    }

    @Test
    void aceptaDocumentoNoRegistrado() {
        assertDoesNotThrow(() -> validacion.validarDocumentoNoRegistrado("1234567890", false));
    }

    @Test
    void aceptaClaveConLongitudYComposicionValidas() {
        assertDoesNotThrow(() -> validacion.validarClave("Clave123*"));
    }

    @Test
    void rechazaClaveCorta() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validarClave("Ab1"));

        assertThat(ex.getMessage()).contains("clave");
    }

    @Test
    void rechazaClaveSinDigitos() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validarClave("SoloLetras"));

        assertThat(ex.getMessage()).contains("clave");
    }

    @Test
    void rechazaClaveSinLetras() {
        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validarClave("12345678"));

        assertThat(ex.getMessage()).contains("clave");
    }
}
