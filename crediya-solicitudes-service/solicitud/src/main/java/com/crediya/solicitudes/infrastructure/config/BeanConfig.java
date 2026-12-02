package com.crediya.solicitudes.infrastructure.config;

import com.crediya.solicitudes.domain.service.CalculoDeudaMensualDomainService;
import com.crediya.solicitudes.domain.service.ReglasSolicitudDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ReglasSolicitudDomainService reglasSolicitudDomainService() {
        return new ReglasSolicitudDomainService();
    }

    @Bean
    public CalculoDeudaMensualDomainService calculoDeudaMensualDomainService() {
        return new CalculoDeudaMensualDomainService();
    }
}
