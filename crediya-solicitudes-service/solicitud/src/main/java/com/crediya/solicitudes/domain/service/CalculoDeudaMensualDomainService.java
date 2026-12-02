package com.crediya.solicitudes.domain.service;

import com.crediya.solicitudes.domain.model.SolicitudPrestamo;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula la deuda mensual que generan las solicitudes ya aprobadas de un
 * cliente.
 *
 * <p>Se usa el sistema de amortizacion frances: la cuota mensual se obtiene con
 * la tasa de interes anual del tipo de prestamo y el plazo en meses. El calculo
 * es determinista y no depende de Spring ni de la base de datos.</p>
 */
public class CalculoDeudaMensualDomainService {

    private static final int MESES_POR_ANIO = 12;
    private static final int ESCALA_CUOTA = 2;
    private static final MathContext PRECISION = MathContext.DECIMAL128;

    /**
     * Suma las cuotas mensuales de todas las solicitudes aprobadas recibidas.
     */
    public BigDecimal calcularDeudaTotalMensual(List<SolicitudPrestamo> solicitudesAprobadas) {
        if (solicitudesAprobadas == null || solicitudesAprobadas.isEmpty()) {
            return BigDecimal.ZERO.setScale(ESCALA_CUOTA, RoundingMode.HALF_UP);
        }

        return solicitudesAprobadas.stream()
                .map(this::calcularCuotaMensual)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(ESCALA_CUOTA, RoundingMode.HALF_UP);
    }

    /**
     * Agrupa la deuda mensual por documento de identidad en una sola pasada.
     *
     * <p>El servicio de aplicacion lo usa para resolver la deuda de toda una
     * pagina de solicitudes sin consultar la base de datos una vez por cliente.</p>
     */
    public Map<String, BigDecimal> calcularDeudaTotalMensualPorDocumento(
            List<SolicitudPrestamo> solicitudesAprobadas) {
        Map<String, BigDecimal> deudas = new LinkedHashMap<>();
        if (solicitudesAprobadas == null || solicitudesAprobadas.isEmpty()) {
            return deudas;
        }

        for (SolicitudPrestamo solicitud : solicitudesAprobadas) {
            deudas.merge(
                    solicitud.documentoIdentidad(),
                    calcularCuotaMensual(solicitud),
                    BigDecimal::add
            );
        }

        deudas.replaceAll((documento, deuda) -> deuda.setScale(ESCALA_CUOTA, RoundingMode.HALF_UP));
        return deudas;
    }

    /**
     * Cuota mensual bajo amortizacion francesa.
     *
     * <pre>
     * cuota = monto * i / (1 - (1 + i)^(-plazo))
     * </pre>
     */
    public BigDecimal calcularCuotaMensual(SolicitudPrestamo solicitud) {
        BigDecimal monto = solicitud.monto();
        int plazoMeses = solicitud.plazoMeses();

        if (monto == null || monto.signum() <= 0 || plazoMeses <= 0) {
            return BigDecimal.ZERO.setScale(ESCALA_CUOTA, RoundingMode.HALF_UP);
        }

        BigDecimal tasaAnual = solicitud.tipoPrestamo() == null
                ? BigDecimal.ZERO
                : solicitud.tipoPrestamo().tasaInteresAnual();
        BigDecimal tasaMensual = tasaAnual == null
                ? BigDecimal.ZERO
                : tasaAnual.divide(BigDecimal.valueOf(MESES_POR_ANIO * 100),
                        10, RoundingMode.HALF_UP);

        BigDecimal cuota;
        if (tasaMensual.signum() <= 0) {
            // Sin interes: el monto se reparte en partes iguales.
            cuota = monto.divide(BigDecimal.valueOf(plazoMeses), ESCALA_CUOTA, RoundingMode.HALF_UP);
        } else {
            BigDecimal potencia = BigDecimal.ONE.add(tasaMensual).pow(plazoMeses, PRECISION);
            BigDecimal descuento = BigDecimal.ONE.subtract(
                    BigDecimal.ONE.divide(potencia, PRECISION));
            cuota = monto.multiply(tasaMensual, PRECISION)
                    .divide(descuento, PRECISION)
                    .setScale(ESCALA_CUOTA, RoundingMode.HALF_UP);
        }

        return cuota;
    }
}
