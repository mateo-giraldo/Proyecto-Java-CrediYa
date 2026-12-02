package com.crediya.auth.infrastructure.web;

import com.crediya.auth.application.dto.SesionIniciadaResponse;
import com.crediya.auth.domain.exception.CredencialesInvalidasException;
import com.crediya.auth.domain.port.in.IniciarSesionUseCase;
import com.crediya.auth.infrastructure.adapter.in.web.controller.LoginController;
import com.crediya.auth.infrastructure.adapter.in.web.mapper.LoginWebMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoginController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(LoginWebMapper.class)
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IniciarSesionUseCase iniciarSesionUseCase;

    private static final String LOGIN_VALIDO = """
            {
              "correoElectronico": "cliente@crediya.com",
              "clave": "Cliente123*"
            }
            """;

    @Test
    void iniciaSesionYDevuelve200ConToken() throws Exception {
        Instant expiraEn = Instant.parse("2026-12-02T12:00:00Z");
        when(iniciarSesionUseCase.iniciarSesion(any())).thenReturn(new SesionIniciadaResponse(
                "token.jwt.firmado",
                "Bearer",
                3600L,
                expiraEn,
                7L,
                "Cliente",
                "cliente@crediya.com",
                "1234567890",
                "SOLICITANTE",
                "Sesion iniciada exitosamente"
        ));

        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token.jwt.firmado"))
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"))
                .andExpect(jsonPath("$.documentoIdentidad").value("1234567890"));
    }

    @Test
    void devuelve400CuandoFaltanCampos() throws Exception {
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalles.correoElectronico").exists())
                .andExpect(jsonPath("$.detalles.clave").exists());

        verifyNoInteractions(iniciarSesionUseCase);
    }

    @Test
    void devuelve401CuandoLasCredencialesSonIncorrectas() throws Exception {
        when(iniciarSesionUseCase.iniciarSesion(any()))
                .thenThrow(new CredencialesInvalidasException());

        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGIN_VALIDO))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("El correo electronico o la clave son incorrectos"));
    }
}
