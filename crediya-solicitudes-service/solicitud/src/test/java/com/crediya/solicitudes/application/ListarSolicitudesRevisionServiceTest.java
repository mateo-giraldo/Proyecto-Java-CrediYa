package com.crediya.solicitudes.application;

import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.application.service.ListarSolicitudesRevisionService;
import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.model.DatosSolicitante;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.RolUsuario;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.domain.service.CalculoDeudaMensualDomainService;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ListarSolicitudesRevisionServiceTest {

    @Mock
    private SolicitudRepositoryPort solicitudRepository;

    private ListarSolicitudesRevisionService service;
    private CalculoDeudaMensualDomainService calculoDeuda;

    @BeforeEach
    void setUp() {
        calculoDeuda = new CalculoDeudaMensualDomainService();
        service = new ListarSolicitudesRevisionService(
                solicitudRepository,
                new ReglasSolicitudDomainService(),
                calculoDeuda);
    }

    @Test
    void devuelveLaPaginaConLaDeudaMensualDelSolicitante() {
        SolicitudRevisionDetalle detalle = detalle(1L, "1020304050", EstadoSolicitud.PENDIENTE_DE_REVISION);
        PaginaSolicitudes<SolicitudRevisionDetalle> pagina = new PaginaSolicitudes<>(
                List.of(detalle), 0, 10, 1, 1, true, true);

        when(solicitudRepository.listarParaRevision(any())).thenReturn(pagina);
        when(solicitudRepository.listarAprobadasPorDocumentos(List.of("1020304050")))
                .thenReturn(List.of(solicitudAprobada("1020304050", "1200000", 12)));

        PaginaSolicitudes<SolicitudRevisionDetalle> resultado = service.listar(
                new ListarSolicitudesQuery(null, null, null, 0, 10),
                asesor());

        assertThat(resultado.totalElementos()).isEqualTo(1);
        assertThat(resultado.contenido()).hasSize(1);
        assertThat(resultado.contenido().get(0).deudaTotalMensualSolicitudesAprobadas())
                .isEqualByComparingTo("100000.00");
    }

    @Test
    void devuelveCeroCuandoElSolicitanteNoTieneSolicitudesAprobadas() {
        PaginaSolicitudes<SolicitudRevisionDetalle> pagina = new PaginaSolicitudes<>(
                List.of(detalle(1L, "1020304050", EstadoSolicitud.RECHAZADA)),
                0, 10, 1, 1, true, true);

        when(solicitudRepository.listarParaRevision(any())).thenReturn(pagina);
        when(solicitudRepository.listarAprobadasPorDocumentos(List.of("1020304050")))
                .thenReturn(List.of());

        PaginaSolicitudes<SolicitudRevisionDetalle> resultado = service.listar(
                new ListarSolicitudesQuery(null, null, null, 0, 10),
                asesor());

        assertThat(resultado.contenido().get(0).deudaTotalMensualSolicitudesAprobadas())
                .isEqualByComparingTo("0.00");
    }

    @Test
    void rechazaUsuariosQueNoSonAsesores() {
        UsuarioAutenticado cliente = new UsuarioAutenticado(
                7L, "cliente@crediya.com", "1234567890", RolUsuario.SOLICITANTE);

        assertThatThrownBy(() -> service.listar(
                new ListarSolicitudesQuery(null, null, null, 0, 10), cliente))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessageContaining("asesor");

        verifyNoInteractions(solicitudRepository);
    }

    @Test
    void rechazaUnEstadoQueNoRequiereRevision() {
        assertThatThrownBy(() -> service.listar(
                new ListarSolicitudesQuery(EstadoSolicitud.APROBADA, null, null, 0, 10),
                asesor()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("Pendiente de revision");

        verify(solicitudRepository, never()).listarParaRevision(any());
    }

    @Test
    void rechazaPaginacionInvalida() {
        assertThatThrownBy(() -> service.listar(
                new ListarSolicitudesQuery(null, null, null, -1, 10),
                asesor()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("pagina");

        assertThatThrownBy(() -> service.listar(
                new ListarSolicitudesQuery(null, null, null, 0, 101),
                asesor()))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("tamanio");
    }

    @Test
    void noConsultaLaDeudaCuandoLaPaginaEstaVacia() {
        PaginaSolicitudes<SolicitudRevisionDetalle> vacia = new PaginaSolicitudes<>(
                List.of(), 0, 10, 0, 0, true, true);

        when(solicitudRepository.listarParaRevision(any())).thenReturn(vacia);

        PaginaSolicitudes<SolicitudRevisionDetalle> resultado = service.listar(
                new ListarSolicitudesQuery(null, null, null, 0, 10),
                asesor());

        assertThat(resultado.vacia()).isTrue();
        verify(solicitudRepository, never()).listarAprobadasPorDocumentos(any());
    }

    private UsuarioAutenticado asesor() {
        return new UsuarioAutenticado(2L, "asesor@crediya.com", "1000000002", RolUsuario.ASESOR);
    }

    private SolicitudRevisionDetalle detalle(Long id, String documento, EstadoSolicitud estado) {
        return new SolicitudRevisionDetalle(
                id,
                new BigDecimal("5000000"),
                24,
                new DatosSolicitante(documento, "Cliente Prueba", "cliente@crediya.com",
                        new BigDecimal("2500000")),
                "LIBRE_INVERSION",
                "Credito de libre inversion",
                new BigDecimal("18.50"),
                estado,
                LocalDateTime.now(),
                BigDecimal.ZERO);
    }

    private SolicitudPrestamo solicitudAprobada(String documento, String monto, int plazoMeses) {
        TipoPrestamo tipo = new TipoPrestamo(
                1L, "PERSONAL", "Credito personal", BigDecimal.ZERO,
                new BigDecimal("500000"), new BigDecimal("20000000"), 3, 48, true);

        return new SolicitudPrestamo(
                99L,
                documento,
                new BigDecimal(monto),
                plazoMeses,
                tipo,
                EstadoSolicitud.APROBADA,
                LocalDateTime.now());
    }
}
