package com.crediya.auth.domain;

import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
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
                new BigDecimal("2500000.00"),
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
                "ana@correo.com", BigDecimal.TEN, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("nombres");
    }

    @Test
    void rechazaApellidosNulos() {
        Usuario usuario = new Usuario(null, "Ana", null, null, null, null,
                "ana@correo.com", BigDecimal.TEN, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("apellidos");
    }

    @Test
    void rechazaCorreoConFormatoInvalido() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "correo-invalido", BigDecimal.TEN, Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("correo_electronico");
    }

    @Test
    void rechazaSalarioNegativo() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", new BigDecimal("-1"), Rol.SOLICITANTE);

        assertThrows(DatoInvalidoException.class, () -> validacion.validar(usuario));
    }

    @Test
    void rechazaSalarioMayorAlMaximo() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", new BigDecimal("15000001"), Rol.SOLICITANTE);

        DatoInvalidoException ex = assertThrows(DatoInvalidoException.class,
                () -> validacion.validar(usuario));

        assertThat(ex.getMessage()).contains("salario_base");
    }

    @Test
    void aceptaSalarioEnElLimiteSuperior() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", null, null, null,
                "ana@correo.com", new BigDecimal("15000000"), Rol.SOLICITANTE);

        assertDoesNotThrow(() -> validacion.validar(usuario));
    }

    @Test
    void rechazaFechaDeNacimientoFutura() {
        Usuario usuario = new Usuario(null, "Ana", "Perez", LocalDate.now().plusDays(1),
                null, null, "ana@correo.com", BigDecimal.TEN, Rol.SOLICITANTE);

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
}
