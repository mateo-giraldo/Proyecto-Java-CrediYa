package com.crediya.solicitudes.domain;

import com.crediya.solicitudes.domain.exception.ClienteNoEncontradoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReglasSolicitudDomainServiceTest {

    private final ReglasSolicitudDomainService reglas = new ReglasSolicitudDomainService();

    @Test
    void aceptaDocumentoMontoYPlazoValidos() {
        assertThatCode(() -> reglas.validarDatosSolicitud(
                "1020304050", new BigDecimal("5000000"), 24))
                .doesNotThrowAnyException();
    }

    @Test
    void rechazaDocumentoConFormatoInvalido() {
        assertThatThrownBy(() -> reglas.validarDatosSolicitud(
                "ABC123", new BigDecimal("5000000"), 24))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("documento");
    }

    @Test
    void rechazaMontoNuloOCero() {
        assertThatThrownBy(() -> reglas.validarDatosSolicitud("1020304050", null, 24))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("monto");

        assertThatThrownBy(() -> reglas.validarDatosSolicitud(
                "1020304050", BigDecimal.ZERO, 24))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("mayor que cero");
    }

    @Test
    void rechazaPlazoFueraDelRango() {
        assertThatThrownBy(() -> reglas.validarDatosSolicitud(
                "1020304050", new BigDecimal("5000000"), 0))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("plazo");

        assertThatThrownBy(() -> reglas.validarDatosSolicitud(
                "1020304050", new BigDecimal("5000000"), 361))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("plazo");
    }

    @Test
    void rechazaClienteInexistente() {
        assertThatThrownBy(() -> reglas.validarClienteActivo("1020304050", false))
                .isInstanceOf(ClienteNoEncontradoException.class)
                .hasMessageContaining("1020304050");
    }

    @Test
    void rechazaTipoPrestamoInactivo() {
        TipoPrestamo inactivo = new TipoPrestamo(
                1L, "LIBRE_INVERSION", "Libre inversion", new BigDecimal("18.50"),
                new BigDecimal("1000000"), new BigDecimal("50000000"), 6, 60, false);

        assertThatThrownBy(() -> reglas.validarTipoPrestamoDisponible(inactivo))
                .isInstanceOf(TipoPrestamoNoExisteException.class)
                .hasMessageContaining("LIBRE_INVERSION");
    }
}
