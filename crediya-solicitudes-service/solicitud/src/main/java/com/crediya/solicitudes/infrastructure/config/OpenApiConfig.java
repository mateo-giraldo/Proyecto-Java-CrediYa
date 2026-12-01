package com.crediya.solicitudes.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crediyaSolicitudesOpenApi() {
        return new OpenAPI().info(new Info()
                .title("CrediYa - Microservicio de Solicitudes")
                .description("API para registrar y consultar solicitudes de prestamo")
                .version("1.0.0")
                .contact(new Contact().name("CrediYa")));
    }
}
