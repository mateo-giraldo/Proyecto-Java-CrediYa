package com.crediya.solicitudes.application;

import com.crediya.solicitudes.application.command.CrearSolicitudCommand;
import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.application.service.RegistrarSolicitudService;
import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.exception.ClienteNoEncontradoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.model.RolUsuario;
import com.crediya.solicitudes.domain.model.SolicitudPrestamo;
import com.crediya.solicitudes.domain.model.TipoPrestamo;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.out.ClienteConsultaPort;
import com.crediya.solicitudes.domain.port.out.SolicitudEventPublisherPort;
import com.crediya.solicitudes.domain.port.out.SolicitudRepositoryPort;
import com.crediya.solicitudes.domain.port.out.TipoPrestamoRepositoryPort;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarSolicitudServiceTest {

    @Mock
    private SolicitudRepositoryPort solicitudRepository;
    @Mock
    private TipoPrestamoRepositoryPort tipoPrestamoRepository;
    @Mock
    private ClienteConsultaPort clienteConsultaPort;
    @Mock
    private SolicitudEventPublisherPort solicitudEventPublisher;

    private RegistrarSolicitudService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarSolicitudService(
                solicitudRepository,
                tipoPrestamoRepository,
                clienteConsultaPort,
                solicitudEventPublisher,
                new ReglasSolicitudDomainService()
        );
    }

    @Test
    void registraSolicitudEnEstadoPendienteDeRevision() {
        TipoPrestamo tipo = tipoPrestamoActivo();
        when(clienteConsultaPort.existeClienteActivo("1020304050")).thenReturn(true);
        when(tipoPrestamoRepository.buscarPorIdentificador("LIBRE_INVERSION"))
                .thenReturn(Optional.of(tipo));
        when(solicitudRepository.guardar(any(SolicitudPrestamo.class)))
                .thenAnswer(invocacion -> {
                    SolicitudPrestamo recibida = invocacion.getArgument(0);
                    return new SolicitudPrestamo(
                            99L,
                            recibida.documentoIdentidad(),
                            recibida.monto(),
                            recibida.plazoMeses(),
                            recibida.tipoPrestamo(),
                            recibida.estado(),
                            recibida.fechaSolicitud()
                    );
                });

        SolicitudCreadaResponse response = service.registrar(commandValido(), cliente("1020304050"));

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.documentoIdentidad()).isEqualTo("1020304050");
        assertThat(response.tipoPrestamo()).isEqualTo("LIBRE_INVERSION");
        assertThat(response.estado()).isEqualTo("PENDIENTE_DE_REVISION");
        assertThat(response.estadoDescripcion()).isEqualTo("Pendiente de revisión");
        assertThat(response.mensaje()).contains("Pendiente de revisión");
        verify(solicitudRepository).guardar(any(SolicitudPrestamo.class));
        verify(solicitudEventPublisher).publicarSolicitudRegistrada(any(SolicitudPrestamo.class));
    }

    @Test
    void rechazaUsuarioQueNoEsCliente() {
        UsuarioAutenticado asesor = new UsuarioAutenticado(
                2L, "asesor@crediya.com", "1000000002", RolUsuario.ASESOR);

        assertThatThrownBy(() -> service.registrar(commandValido(), asesor))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessageContaining("clientes");

        verifyNoInteractions(solicitudRepository, tipoPrestamoRepository, clienteConsultaPort);
    }

    @Test
    void rechazaSolicitudParaOtroDocumento() {
        assertThatThrownBy(() -> service.registrar(commandValido(), cliente("1098765432")))
                .isInstanceOf(AccesoDenegadoException.class)
                .hasMessageContaining("propio documento");

        verifyNoInteractions(solicitudRepository, tipoPrestamoRepository, clienteConsultaPort);
    }

    @Test
    void rechazaTipoPrestamoInexistente() {
        when(clienteConsultaPort.existeClienteActivo("1020304050")).thenReturn(true);
        when(tipoPrestamoRepository.buscarPorIdentificador("NO_EXISTE"))
                .thenReturn(Optional.empty());

        CrearSolicitudCommand command = new CrearSolicitudCommand(
                "1020304050", new BigDecimal("5000000"), 24, "NO_EXISTE");

        assertThatThrownBy(() -> service.registrar(command, cliente("1020304050")))
                .isInstanceOf(TipoPrestamoNoExisteException.class)
                .hasMessageContaining("NO_EXISTE");
        verify(solicitudRepository, never()).guardar(any());
    }

    @Test
    void rechazaClienteInexistente() {
        when(clienteConsultaPort.existeClienteActivo("9999999999")).thenReturn(false);

        CrearSolicitudCommand command = new CrearSolicitudCommand(
                "9999999999", new BigDecimal("5000000"), 24, "LIBRE_INVERSION");

        assertThatThrownBy(() -> service.registrar(command, cliente("9999999999")))
                .isInstanceOf(ClienteNoEncontradoException.class)
                .hasMessageContaining("9999999999");
        verify(tipoPrestamoRepository, never()).buscarPorIdentificador(any());
    }

    @Test
    void rechazaTipoPrestamoInactivo() {
        when(clienteConsultaPort.existeClienteActivo("1020304050")).thenReturn(true);
        when(tipoPrestamoRepository.buscarPorIdentificador("LIBRE_INVERSION"))
                .thenReturn(Optional.of(new TipoPrestamo(
                        1L, "LIBRE_INVERSION", "Libre inversion", new BigDecimal("18.50"),
                        new BigDecimal("1000000"), new BigDecimal("50000000"), 6, 60, false)));

        assertThatThrownBy(() -> service.registrar(commandValido(), cliente("1020304050")))
                .isInstanceOf(TipoPrestamoNoExisteException.class);
        verify(solicitudRepository, never()).guardar(any());
    }

    @Test
    void rechazaPlazoInvalidoAntesDeConsultarDependencias() {
        CrearSolicitudCommand command = new CrearSolicitudCommand(
                "1020304050", new BigDecimal("5000000"), 0, "LIBRE_INVERSION");

        assertThatThrownBy(() -> service.registrar(command, cliente("1020304050")))
                .isInstanceOf(SolicitudInvalidaException.class)
                .hasMessageContaining("plazo");
        verify(clienteConsultaPort, never()).existeClienteActivo(any());
    }

    private CrearSolicitudCommand commandValido() {
        return new CrearSolicitudCommand(
                "1020304050", new BigDecimal("5000000"), 24, "LIBRE_INVERSION");
    }

    private UsuarioAutenticado cliente(String documento) {
        return new UsuarioAutenticado(7L, "cliente@crediya.com", documento, RolUsuario.SOLICITANTE);
    }

    private TipoPrestamo tipoPrestamoActivo() {
        return new TipoPrestamo(
                1L,
                "LIBRE_INVERSION",
                "Credito de libre inversion",
                new BigDecimal("18.50"),
                new BigDecimal("1000000"),
                new BigDecimal("50000000"),
                6,
                60,
                true
        );
    }
}
