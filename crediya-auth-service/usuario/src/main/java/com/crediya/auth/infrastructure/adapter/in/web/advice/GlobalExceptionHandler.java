package com.crediya.auth.infrastructure.adapter.in.web.advice;

import com.crediya.auth.domain.exception.ClienteNoAutorizadoException;
import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.CredencialesInvalidasException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.exception.DocumentoDuplicadoException;
import com.crediya.auth.domain.exception.TokenInvalidoException;
import com.crediya.auth.infrastructure.adapter.in.web.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Traduce cualquier excepcion a una respuesta JSON controlada.
 *
 * <p>Objetivo: que el cliente NUNCA reciba un stack trace, un mensaje de
 * Hibernate ni un 500 sin explicacion. El detalle tecnico se registra en logs.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex,
                                                           HttpServletRequest request) {
        Map<String, String> detalles = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> detalles.putIfAbsent(error.getField(), error.getDefaultMessage()));

        log.warn("Error de validacion en {}: {}", request.getRequestURI(), detalles);
        return construir(HttpStatus.BAD_REQUEST, "La solicitud contiene datos invalidos", request, detalles);
    }

    @ExceptionHandler(DatoInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarDatoInvalido(DatoInvalidoException ex,
                                                             HttpServletRequest request) {
        log.warn("Dato invalido en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(CorreoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarCorreoDuplicado(CorreoDuplicadoException ex,
                                                                HttpServletRequest request) {
        log.warn("Correo duplicado en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DocumentoDuplicadoException.class)
    public ResponseEntity<ErrorResponse> manejarDocumentoDuplicado(DocumentoDuplicadoException ex,
                                                                   HttpServletRequest request) {
        log.warn("Documento duplicado en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.CONFLICT, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(CredencialesInvalidasException.class)
    public ResponseEntity<ErrorResponse> manejarCredencialesInvalidas(CredencialesInvalidasException ex,
                                                                      HttpServletRequest request) {
        log.warn("Credenciales invalidas en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.UNAUTHORIZED, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(TokenInvalidoException.class)
    public ResponseEntity<ErrorResponse> manejarTokenInvalido(TokenInvalidoException ex,
                                                              HttpServletRequest request) {
        log.warn("Token invalido en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.UNAUTHORIZED, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler({ClienteNoAutorizadoException.class, AccessDeniedException.class})
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(RuntimeException ex,
                                                               HttpServletRequest request) {
        log.warn("Acceso denegado en {}: {}", request.getRequestURI(), ex.getMessage());
        String mensaje = ex instanceof ClienteNoAutorizadoException
                ? ex.getMessage()
                : "No tiene permisos para realizar esta operacion";
        return construir(HttpStatus.FORBIDDEN, mensaje, request, Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> manejarNoAutenticado(AuthenticationException ex,
                                                              HttpServletRequest request) {
        log.warn("Solicitud no autenticada en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.UNAUTHORIZED,
                "Debe iniciar sesion para acceder a este recurso", request, Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarCuerpoIlegible(HttpMessageNotReadableException ex,
                                                               HttpServletRequest request) {
        log.warn("Cuerpo de solicitud ilegible en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es valido o tiene un formato incorrecto",
                request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException ex,
                                                           HttpServletRequest request) {
        log.warn("Violacion de integridad en {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return construir(HttpStatus.CONFLICT,
                "Ya existe un usuario con los mismos datos",
                request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRecursoNoEncontrado(NoResourceFoundException ex,
                                                                    HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "El recurso solicitado no existe", request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodoNoSoportado(HttpRequestMethodNotSupportedException ex,
                                                                  HttpServletRequest request) {
        return construir(HttpStatus.METHOD_NOT_ALLOWED,
                "El metodo HTTP no esta permitido para este recurso", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorInesperado(Exception ex,
                                                                HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error inesperado. Contacte al administrador",
                request, Map.of());
    }

    private ResponseEntity<ErrorResponse> construir(HttpStatus status,
                                                    String mensaje,
                                                    HttpServletRequest request,
                                                    Map<String, String> detalles) {
        ErrorResponse body = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI(),
                detalles
        );
        return ResponseEntity.status(status).body(body);
    }
}
