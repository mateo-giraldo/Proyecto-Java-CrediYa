package com.crediya.solicitudes.domain;

import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.service.CalculoDeudaMensualDomainService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CalculoDeudaMensualDomainServiceTest {

    private final CalculoDeudaMensualDomainService calculo = new CalculoDeudaMensualDomainService();

    @Test
    void calculaLaCuotaSinInteresComoMontoEntrePlazo() {
        SolicitudPrestamo solicitud = solicitudAprobada(
                "1020304050", "1200000", 12, BigDecimal.ZERO);

        BigDecimal cuota = calculo.calcularCuotaMensual(solicitud);

        assertThat(cuota).isEqualByComparingTo("100000.00");
    }

    @Test
    void calculaLaCuotaConAmortizacionFrancesa() {
        SolicitudPrestamo solicitud = solicitudAprobada(
                "1020304050", "1000000", 12, new BigDecimal("12.00"));

        BigDecimal cuota = calculo.calcularCuotaMensual(solicitud);

        assertThat(cuota).isEqualByComparingTo("88848.79");
    }

    @Test
    void sumaLasCuotasDeTodasLasSolicitudesAprobadas() {
        List<SolicitudPrestamo> aprobadas = List.of(
                solicitudAprobada("1020304050", "1200000", 12, BigDecimal.ZERO),
                solicitudAprobada("1020304050", "600000", 12, BigDecimal.ZERO));

        BigDecimal deuda = calculo.calcularDeudaTotalMensual(aprobadas);

        assertThat(deuda).isEqualByComparingTo("150000.00");
    }

    @Test
    void agrupaLaDeudaPorDocumentoSinConsultarDosVeces() {
        List<SolicitudPrestamo> aprobadas = List.of(
                solicitudAprobada("1020304050", "1200000", 12, BigDecimal.ZERO),
                solicitudAprobada("1098765432", "2400000", 12, BigDecimal.ZERO),
                solicitudAprobada("1020304050", "600000", 12, BigDecimal.ZERO));

        Map<String, BigDecimal> deudas = calculo.calcularDeudaTotalMensualPorDocumento(aprobadas);

        assertThat(deudas).containsOnlyKeys("1020304050", "1098765432");
        assertThat(deudas.get("1020304050")).isEqualByComparingTo("150000.00");
        assertThat(deudas.get("1098765432")).isEqualByComparingTo("200000.00");
    }

    @Test
    void devuelveCeroCuandoNoHaySolicitudesAprobadas() {
        assertThat(calculo.calcularDeudaTotalMensual(List.of()))
                .isEqualByComparingTo("0.00");
        assertThat(calculo.calcularDeudaTotalMensual(null))
                .isEqualByComparingTo("0.00");
        assertThat(calculo.calcularDeudaTotalMensualPorDocumento(List.of())).isEmpty();
    }

    private SolicitudPrestamo solicitudAprobada(
            String documento,
            String monto,
            int plazoMeses,
            BigDecimal tasaInteresAnual
    ) {
        TipoPrestamo tipoPrestamo = new TipoPrestamo(
                1L,
                "PERSONAL",
                "Credito personal",
                tasaInteresAnual,
                new BigDecimal("500000"),
                new BigDecimal("20000000"),
                3,
                48,
                true);

        return new SolicitudPrestamo(
                1L,
                documento,
                new BigDecimal(monto),
                plazoMeses,
                tipoPrestamo,
                EstadoSolicitud.APROBADA,
                LocalDateTime.now());
    }
}
