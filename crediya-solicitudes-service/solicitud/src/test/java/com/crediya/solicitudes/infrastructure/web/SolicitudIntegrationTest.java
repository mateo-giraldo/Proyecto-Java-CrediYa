package com.crediya.solicitudes.infrastructure.web;

import com.crediya.solicitudes.infrastructure.adapter.out.persistence.entity.SolicitudEntity;
import com.crediya.solicitudes.infrastructure.adapter.out.persistence.repository.SpringDataSolicitudRepository;
import com.crediya.solicitudes.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:solicitudes_it;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=validate",
        "spring.flyway.enabled=true",
        "spring.h2.console.enabled=false"
})
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SolicitudIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataSolicitudRepository springDataSolicitudRepository;

    @Autowired
    private JwtProperties jwtProperties;

    @Test
    void registraSolicitudConDatosValidosYPersisteEnH2() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1234567890", "SOLICITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1234567890",
                                  "monto": 3500000,
                                  "plazoMeses": 18,
                                  "tipoPrestamo": "PERSONAL"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.estado").value("PENDIENTE_DE_REVISION"))
                .andExpect(jsonPath("$.estadoDescripcion").value("Pendiente de revisión"))
                .andExpect(jsonPath("$.tipoPrestamo").value("PERSONAL"));

        List<SolicitudEntity> solicitudes = springDataSolicitudRepository.findAll();
        assertThat(solicitudes)
                .anyMatch(solicitud -> "1234567890".equals(solicitud.getDocumentoIdentidad())
                        && "PENDIENTE_DE_REVISION".equals(solicitud.getEstado().name()));
    }

    @Test
    void rechazaSolicitudSinToken() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1234567890",
                                  "monto": 3500000,
                                  "plazoMeses": 18,
                                  "tipoPrestamo": "PERSONAL"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value(containsString("iniciar sesion")));
    }

    @Test
    void rechazaTokenDeAdministrador() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1234567890", "ADMINISTRADOR"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1234567890",
                                  "monto": 3500000,
                                  "plazoMeses": 18,
                                  "tipoPrestamo": "PERSONAL"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaSolicitudParaUnDocumentoDistintoAlDelToken() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1020304050", "SOLICITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1234567890",
                                  "monto": 3500000,
                                  "plazoMeses": 18,
                                  "tipoPrestamo": "PERSONAL"
                                }
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value(containsString("propio documento")));
    }

    @Test
    void rechazaTokenConFirmaInvalida() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer token.invalido")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1234567890",
                                  "monto": 3500000,
                                  "plazoMeses": 18,
                                  "tipoPrestamo": "PERSONAL"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaTipoPrestamoQueNoExisteSinPersistir() throws Exception {
        long antes = springDataSolicitudRepository.count();

        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1020304050", "SOLICITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "1020304050",
                                  "monto": 5000000,
                                  "plazoMeses": 24,
                                  "tipoPrestamo": "TIPO_INEXISTENTE"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("TIPO_INEXISTENTE")));

        assertThat(springDataSolicitudRepository.count()).isEqualTo(antes);
    }

    @Test
    void rechazaClienteQueNoExiste() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("9999999999", "SOLICITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "9999999999",
                                  "monto": 5000000,
                                  "plazoMeses": 24,
                                  "tipoPrestamo": "LIBRE_INVERSION"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("9999999999")));
    }

    @Test
    void rechazaSolicitudConDatosInvalidos() throws Exception {
        mockMvc.perform(post("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1234567890", "SOLICITANTE"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "documentoIdentidad": "ABC",
                                  "monto": 0,
                                  "plazoMeses": 0,
                                  "tipoPrestamo": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void listaSolicitudesParaRevisionConTokenDeAsesor() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("pagina", "0")
                        .param("tamanio", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contenido").isArray())
                .andExpect(jsonPath("$.totalElementos", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.contenido[0].email").exists())
                .andExpect(jsonPath("$.contenido[0].nombre").exists())
                .andExpect(jsonPath("$.contenido[0].monto").exists())
                .andExpect(jsonPath("$.contenido[0].plazoMeses").exists())
                .andExpect(jsonPath("$.contenido[0].tipoPrestamo").exists())
                .andExpect(jsonPath("$.contenido[0].tasaInteres").exists())
                .andExpect(jsonPath("$.contenido[0].estadoSolicitud").exists())
                .andExpect(jsonPath("$.contenido[0].salarioBase").exists())
                .andExpect(jsonPath("$.contenido[0].deudaTotalMensualSolicitudesAprobadas").exists());
    }

    @Test
    void filtraSolicitudesParaRevisionPorEstado() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("estado", "RECHAZADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.contenido[*].estadoSolicitud", everyItem(is("RECHAZADA"))));
    }

    @Test
    void calculaLaDeudaMensualDeLasSolicitudesAprobadasDelSolicitante() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("documentoIdentidad", "1234567890"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElementos", greaterThanOrEqualTo(1)))
                .andExpect(jsonPath("$.contenido[0].deudaTotalMensualSolicitudesAprobadas",
                        greaterThan(0.0)));
    }

    @Test
    void rechazaElListadoSinToken() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void rechazaElListadoParaUnCliente() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1234567890", "SOLICITANTE")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaElListadoParaUnAdministrador() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000001", "ADMINISTRADOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void rechazaUnEstadoQueNoRequiereRevision() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("estado", "APROBADA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("no es valido")));
    }

    @Test
    void rechazaUnaPaginaConFormatoInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("pagina", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("pagina")));
    }

    @Test
    void rechazaUnDocumentoConFormatoInvalido() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("documentoIdentidad", "ABC"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void rechazaUnTamanioDePaginaFueraDeRango() throws Exception {
        mockMvc.perform(get("/api/v1/solicitud")
                        .header("Authorization", "Bearer " + token("1000000002", "ASESOR"))
                        .param("tamanio", "101"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    /**
     * Genera un token con la misma firma que usa el microservicio de autenticacion.
     */
    private String token(String documento, String rol) {
        SecretKey clave = Keys.hmacShaKeyFor(
                jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
        Instant ahora = Instant.now();

        return Jwts.builder()
                .issuer("crediya-auth")
                .subject("test@crediya.com")
                .claim("uid", "7")
                .claim("documento", documento)
                .claim("rol", rol)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusSeconds(3600)))
                .signWith(clave)
                .compact();
    }
}
