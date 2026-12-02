package com.crediya.solicitudes.infrastructure.web;

import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.model.DatosSolicitante;
import com.crediya.solicitudes.domain.model.EstadoSolicitud;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.RolUsuario;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
import com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import com.crediya.solicitudes.infrastructure.adapter.in.web.controller.SolicitudController;
import com.crediya.solicitudes.infrastructure.adapter.in.web.mapper.SolicitudWebMapper;
import com.crediya.solicitudes.infrastructure.adapter.in.web.security.UsuarioAutenticadoProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SolicitudController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(SolicitudWebMapper.class)
class SolicitudControllerGetTest {

    private static final UsuarioAutenticado ASESOR =
            new UsuarioAutenticado(2L, "asesor@crediya.com", "1000000002", RolUsuario.ASESOR);

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrarSolicitudUseCase registrarSolicitudUseCase;

    @MockBean
    private ListarSolicitudesRevisionUseCase listarSolicitudesRevisionUseCase;

    @MockBean
    private UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    @Test
    void devuelveElListadoPaginadoConLosDatosQueNecesitaElAsesor() throws Exception {
        when(usuarioAutenticadoProvider.obtener()).thenReturn(ASESOR);
        when(listarSolicitudesRevisionUseCase.listar(any(), any()))
                .thenReturn(paginaConUnaSolicitud());

        mockMvc.perform(get("/api/v1/solicitud")
                        .param("estado", "PENDIENTE_DE_REVISION")
                        .param("pagina", "0")
                        .param("tamanio", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido", org.hamcrest.Matchers.hasSize(1)))
                .andExpect(jsonPath("$.contenido[0].id").value(1))
                .andExpect(jsonPath("$.contenido[0].monto").value(5000000))
                .andExpect(jsonPath("$.contenido[0].plazoMeses").value(24))
                .andExpect(jsonPath("$.contenido[0].email").value("cliente@crediya.com"))
                .andExpect(jsonPath("$.contenido[0].nombre").value("Cliente Prueba"))
                .andExpect(jsonPath("$.contenido[0].tipoPrestamo").value("LIBRE_INVERSION"))
                .andExpect(jsonPath("$.contenido[0].tasaInteres").value(18.50))
                .andExpect(jsonPath("$.contenido[0].estadoSolicitud").value("PENDIENTE_DE_REVISION"))
                .andExpect(jsonPath("$.contenido[0].estadoDescripcion").value("Pendiente de revisión"))
                .andExpect(jsonPath("$.contenido[0].salarioBase").value(2500000))
                .andExpect(jsonPath("$.contenido[0].deudaTotalMensualSolicitudesAprobadas").value(100000.00))
                .andExpect(jsonPath("$.totalElementos").value(1))
                .andExpect(jsonPath("$.totalPaginas").value(1))
                .andExpect(jsonPath("$.primera").value(true))
                .andExpect(jsonPath("$.ultima").value(true));
    }

    @Test
    void respondeBadRequestCuandoLaPaginaNoEsNumerica() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud").param("pagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("pagina")));
    }

    @Test
    void respondeBadRequestCuandoElEstadoNoEsValido() throws Exception {
        when(usuarioAutenticadoProvider.obtener()).thenReturn(ASESOR);
        when(listarSolicitudesRevisionUseCase.listar(any(), any()))
                .thenThrow(new SolicitudInvalidaException(
                        "El estado 'APROBADA' no es valido. Estados permitidos: PENDIENTE_DE_REVISION"));

        mockMvc.perform(get("/api/v1/solicitud").param("estado", "APROBADA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("no es valido")));
    }

    @Test
    void respondeForbiddenCuandoElUsuarioNoEsAsesor() throws Exception {
        when(usuarioAutenticadoProvider.obtener())
                .thenThrow(new AccesoDenegadoException(
                        "Solo un asesor puede consultar las solicitudes pendientes de revision"));

        mockMvc.perform(get("/api/v1/solicitud"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message", containsString("asesor")));
    }

    private PaginaSolicitudes<SolicitudRevisionDetalle> paginaConUnaSolicitud() {
        SolicitudRevisionDetalle detalle = new SolicitudRevisionDetalle(
                1L,
                new BigDecimal("5000000"),
                24,
                new DatosSolicitante("1234567890", "Cliente Prueba",
                        "cliente@crediya.com", new BigDecimal("2500000")),
                "LIBRE_INVERSION",
                "Credito de libre inversion",
                new BigDecimal("18.50"),
                EstadoSolicitud.PENDIENTE_DE_REVISION,
                LocalDateTime.of(2026, 12, 1, 10, 15),
                new BigDecimal("100000.00"));

        return new PaginaSolicitudes<>(List.of(detalle), 0, 10, 1, 1, true, true);
    }
}
