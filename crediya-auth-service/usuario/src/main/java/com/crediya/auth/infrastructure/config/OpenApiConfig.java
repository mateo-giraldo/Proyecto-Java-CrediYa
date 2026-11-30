package com.crediya.auth.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion de la documentacion OpenAPI (Swagger UI).
 * Disponible en: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crediyaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("CrediYa - Autenticacion")
                        .version("v1")
                        .description("API para el registro de usuarios/solicitantes de CrediYa")
                        .contact(new Contact().name("Equipo CrediYa")));
    }
}
