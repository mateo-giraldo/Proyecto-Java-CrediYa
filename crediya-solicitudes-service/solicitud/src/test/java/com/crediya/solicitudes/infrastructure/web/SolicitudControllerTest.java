package com.crediya.solicitudes.infrastructure.web;

import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.domain.exception.ClienteNoEncontradoException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import com.crediya.solicitudes.infrastructure.adapter.in.web.controller.SolicitudController;
import com.crediya.solicitudes.infrastructure.adapter.in.web.mapper.SolicitudWebMapper;
import com.crediya.solicitudes.infrastructure.config.TraceIdFilter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SolicitudController.class)
@Import({SolicitudWebMapper.class, TraceIdFilter.class})
class SolicitudControllerTest {

    private static final String SOLICITUD_VALIDA = """
            {
              "documentoIdentidad": "1020304050",
              "monto": 5000000,
              "plazoMeses": 24,
              "tipoPrestamo": "LIBRE_INVERSION"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrarSolicitudUseCase registrarSolicitudUseCase;

    @Test
    void registraSolicitudYRespondeCreated() throws Exception {
        when(registrarSolicitudUseCase.registrar(any())).thenReturn(new SolicitudCreadaResponse(
                1L,
                "1020304050",
                new BigDecimal("5000000.00"),
                24,
                "LIBRE_INVERSION",
                "Credito de libre inversion",
                "PENDIENTE_DE_REVISION",
                "Pendiente de revisión",
                LocalDateTime.of(2026, 12, 1, 10, 15),
                "Solicitud registrada correctamente. Estado inicial: Pendiente de revisión"
        ));

        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Trace-Id", notNullValue()))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.documentoIdentidad").value("1020304050"))
                .andExpect(jsonPath("$.estado").value("PENDIENTE_DE_REVISION"))
                .andExpect(jsonPath("$.estadoDescripcion").value("Pendiente de revisión"));
    }

    @Test
    void rechazaSolicitudSinCamposObligatorios() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("La solicitud contiene datos invalidos"))
                .andExpect(jsonPath("$.detalles.documentoIdentidad").exists())
                .andExpect(jsonPath("$.detalles.tipoPrestamo").exists());
    }

    @Test
    void respondeNotFoundCuandoElTipoDePrestamoNoExiste() throws Exception {
        when(registrarSolicitudUseCase.registrar(any()))
                .thenThrow(new TipoPrestamoNoExisteException("NO_EXISTE"));

        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("NO_EXISTE")));
    }

    @Test
    void respondeNotFoundCuandoElClienteNoExiste() throws Exception {
        when(registrarSolicitudUseCase.registrar(any()))
                .thenThrow(new ClienteNoEncontradoException("1020304050"));

        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(SOLICITUD_VALIDA))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("1020304050")));
    }

    @Test
    void rechazaCuerpoConFormatoIncorrecto() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{no-es-json}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(
                        "El cuerpo de la solicitud no es valido o tiene un formato incorrecto"));
    }
}
