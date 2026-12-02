package com.crediya.auth.infrastructure.adapter.out.security;

import com.crediya.auth.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Instant;
import java.util.Map;

/**
 * Devuelve un JSON controlado cuando falta el token o no es valido.
 * Evita que Spring Security responda con su pagina de error por defecto.
 */
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(RestAuthenticationEntryPoint.class);

    private final ObjectMapper objectMapper;

    public RestAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        Object errorToken = request.getAttribute(JwtAuthenticationFilter.ATRIBUTO_ERROR_TOKEN);
        String mensaje = errorToken != null
                ? String.valueOf(errorToken)
                : "Debe iniciar sesion para acceder a este recurso";

        log.warn("Solicitud no autenticada en {}: {}", request.getRequestURI(), mensaje);
        escribirRespuesta(response, request, HttpStatus.UNAUTHORIZED, mensaje);
    }

    private void escribirRespuesta(HttpServletResponse response,
                                   HttpServletRequest request,
                                   HttpStatus status,
                                   String mensaje) throws IOException {
        ErrorResponse error = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI(),
                Map.of()
        );

        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getWriter(), error);
    }
}
