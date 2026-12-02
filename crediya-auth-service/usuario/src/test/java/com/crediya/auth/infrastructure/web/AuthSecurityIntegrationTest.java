package com.crediya.auth.infrastructure.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integracion de la HU3: login real contra H2, emision de JWT y
 * proteccion por roles del endpoint de registro de usuarios.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:auth_it;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthSecurityIntegrationTest {

    private static final String CLAVE_ADMIN = "Admin123*";
    private static final String CLAVE_CLIENTE = "Cliente123*";
    private static final String CLAVE_NUEVO_USUARIO = "Prueba123*";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void loginConCredencialesValidasDevuelveTokenYRol() throws Exception {
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin@crediya.com", CLAVE_ADMIN)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.tipoToken").value("Bearer"))
                .andExpect(jsonPath("$.rol").value("ADMINISTRADOR"))
                .andExpect(jsonPath("$.correoElectronico").value("admin@crediya.com"));
    }

    @Test
    void loginConClaveIncorrectaDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("admin@crediya.com", "ClaveIncorrecta123*")))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("El correo electronico o la clave son incorrectos"));
    }

    @Test
    void loginConCorreoInexistenteDevuelve401SinRevelarSiExiste() throws Exception {
        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson("no.existe@crediya.com", CLAVE_ADMIN)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("El correo electronico o la clave son incorrectos"));
    }

    @Test
    void registroSinTokenDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(nuevoCorreo(), nuevoDocumento())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("iniciar sesion")));
    }

    @Test
    void registroConTokenDeClienteDevuelve403() throws Exception {
        String tokenCliente = obtenerToken("cliente@crediya.com", CLAVE_CLIENTE);

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenCliente)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(nuevoCorreo(), nuevoDocumento())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message")
                        .value("No tiene permisos para realizar esta operacion"));
    }

    @Test
    void registroConTokenDeAdministradorCreaUsuarioYPermiteLogin() throws Exception {
        String correo = nuevoCorreo();
        String documento = nuevoDocumento();
        String tokenAdmin = obtenerToken("admin@crediya.com", CLAVE_ADMIN);

        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(correo, documento)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.correoElectronico").value(correo))
                .andExpect(jsonPath("$.documentoIdentidad").value(documento))
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"));

        mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(correo, CLAVE_NUEVO_USUARIO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.rol").value("SOLICITANTE"));
    }

    @Test
    void tokenAlteradoDevuelve401() throws Exception {
        mockMvc.perform(post("/api/v1/usuarios")
                        .header("Authorization", "Bearer token.alterado.invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registroJson(nuevoCorreo(), nuevoDocumento())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message")
                        .value("El token de acceso no es valido o ha expirado"));
    }

    private String obtenerToken(String correo, String clave) throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/v1/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginJson(correo, clave)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode respuesta = objectMapper.readTree(resultado.getResponse().getContentAsString());
        return respuesta.get("token").asText();
    }

    private String loginJson(String correo, String clave) {
        return """
                {
                  "correoElectronico": "%s",
                  "clave": "%s"
                }
                """.formatted(correo, clave);
    }

    private String registroJson(String correo, String documento) {
        return """
                {
                  "nombres": "Usuario",
                  "apellidos": "Prueba",
                  "fechaNacimiento": "1992-03-15",
                  "direccion": "Calle 1 # 2-3",
                  "telefono": "3001112233",
                  "correoElectronico": "%s",
                  "documentoIdentidad": "%s",
                  "salarioBase": 3000000.00,
                  "clave": "%s"
                }
                """.formatted(correo, documento, CLAVE_NUEVO_USUARIO);
    }

    private String nuevoCorreo() {
        return "usuario." + System.nanoTime() + "@crediya.com";
    }

    private String nuevoDocumento() {
        return String.format("%010d", Math.abs(System.nanoTime() % 10_000_000_000L));
    }
}
