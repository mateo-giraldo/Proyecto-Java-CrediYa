package com.crediya.auth.infrastructure.web;

import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.port.in.RegistrarUsuarioUseCase;
import com.crediya.auth.infrastructure.adapter.in.web.controller.UsuarioController;
import com.crediya.auth.infrastructure.adapter.in.web.mapper.UsuarioWebMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(UsuarioWebMapper.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RegistrarUsuarioUseCase registrarUsuarioUseCase;

    private static final String JSON_VALIDO = """
            {
              "nombres": "Ana Maria",
              "apellidos": "Perez Gomez",
              "fechaNacimiento": "1990-05-10",
              "direccion": "Calle 10 # 20-30",
              "telefono": "3001234567",
              "correoElectronico": "ana@correo.com",
              "documentoIdentidad": "1234567890",
              "salarioBase": 2500000.00,
              "clave": "Clave123*"
            }
            """;

    @Test
    void registraUsuarioYDevuelve201() throws Exception {
        when(registrarUsuarioUseCase.registrar(any())).thenReturn(new UsuarioRegistradoResponse(
                1L, "Ana Maria", "Perez Gomez", "ana@correo.com",
                "1234567890", "SOLICITANTE", "Usuario registrado exitosamente"));

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.correoElectronico").value("ana@correo.com"))
                .andExpect(jsonPath("$.documentoIdentidad").value("1234567890"))
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"));
    }

    @Test
    void devuelve400CuandoElJsonNoCumpleLasValidaciones() throws Exception {
        String jsonInvalido = """
                {
                  "nombres": " ",
                  "apellidos": "Perez Gomez",
                  "correoElectronico": "correo-invalido",
                  "documentoIdentidad": "ABC",
                  "salarioBase": 20000000,
                  "clave": "corta"
                }
                """;

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La solicitud contiene datos invalidos"))
                .andExpect(jsonPath("$.detalles.nombres").exists())
                .andExpect(jsonPath("$.detalles.correoElectronico").exists())
                .andExpect(jsonPath("$.detalles.documentoIdentidad").exists())
                .andExpect(jsonPath("$.detalles.salarioBase").exists())
                .andExpect(jsonPath("$.detalles.clave").exists());

        verifyNoInteractions(registrarUsuarioUseCase);
    }

    @Test
    void devuelve400CuandoElCuerpoNoEsJsonValido() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ no-es-json }"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("El cuerpo de la solicitud no es valido o tiene un formato incorrecto"));
    }

    @Test
    void devuelve409CuandoElCorreoYaExiste() throws Exception {
        when(registrarUsuarioUseCase.registrar(any()))
                .thenThrow(new CorreoDuplicadoException("ana@correo.com"));

        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value(
                        "El correo electronico ya se encuentra registrado: ana@correo.com"));
    }
}
