package com.crediya.auth.infrastructure.config;

import com.crediya.auth.domain.service.ValidacionUsuarioDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Registra como beans las clases del dominio, que a proposito no llevan
 * anotaciones de Spring. Asi el dominio queda independiente del framework.
 */
@Configuration
public class BeanConfig {

    @Bean
    public ValidacionUsuarioDomainService validacionUsuarioDomainService() {
        return new ValidacionUsuarioDomainService();
    }

    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
