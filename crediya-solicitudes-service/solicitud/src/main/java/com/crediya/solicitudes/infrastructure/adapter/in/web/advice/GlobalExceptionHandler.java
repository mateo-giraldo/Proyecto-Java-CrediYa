package com.crediya.solicitudes.infrastructure.adapter.in.web.advice;

import com.crediya.solicitudes.domain.exception.AccesoDenegadoException;
import com.crediya.solicitudes.domain.exception.ClienteNoEncontradoException;
import com.crediya.solicitudes.domain.exception.SolicitudInvalidaException;
import com.crediya.solicitudes.domain.exception.TipoPrestamoNoExisteException;
import com.crediya.solicitudes.infrastructure.adapter.in.web.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Traduce todas las excepciones a respuestas JSON controladas. Ningun detalle
 * tecnico o stack trace se expone al consumidor de la API.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(
            MethodArgumentNotValidException ex,
            HttpServletRequest request
    ) {
        Map<String, String> detalles = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> agregarDetalle(detalles, error));

        log.warn("Error de validacion en {}: {}", request.getRequestURI(), detalles);
        return construir(HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos invalidos", request, detalles);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> manejarRestriccion(
            ConstraintViolationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> detalles = ex.getConstraintViolations().stream()
                .collect(Collectors.toMap(
                        violation -> violation.getPropertyPath().toString(),
                        violation -> violation.getMessage(),
                        (primero, segundo) -> primero,
                        LinkedHashMap::new
                ));

        log.warn("Error de restriccion en {}: {}", request.getRequestURI(), detalles);
        return construir(HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos invalidos", request, detalles);
    }

    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarSolicitudInvalida(
            SolicitudInvalidaException ex,
            HttpServletRequest request
    ) {
        log.warn("Solicitud invalida en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(TipoPrestamoNoExisteException.class)
    public ResponseEntity<ErrorResponse> manejarTipoPrestamoNoExiste(
            TipoPrestamoNoExisteException ex,
            HttpServletRequest request
    ) {
        log.warn("Tipo de prestamo no encontrado en {}: {}",
                request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(ClienteNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarClienteNoEncontrado(
            ClienteNoEncontradoException ex,
            HttpServletRequest request
    ) {
        log.warn("Cliente no encontrado en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(
            AccesoDenegadoException ex,
            HttpServletRequest request
    ) {
        log.warn("Acceso denegado en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.FORBIDDEN, ex.getMessage(), request, Map.of());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccessDenied(
            AccessDeniedException ex,
            HttpServletRequest request
    ) {
        log.warn("Acceso denegado por seguridad en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.FORBIDDEN,
                "No tiene permisos para realizar esta operacion", request, Map.of());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> manejarNoAutenticado(
            AuthenticationException ex,
            HttpServletRequest request
    ) {
        log.warn("Solicitud no autenticada en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.UNAUTHORIZED,
                "Debe iniciar sesion para acceder a este recurso", request, Map.of());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarCuerpoIlegible(
            HttpMessageNotReadableException ex,
            HttpServletRequest request
    ) {
        log.warn("Cuerpo de solicitud ilegible en {}: {}",
                request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es valido o tiene un formato incorrecto",
                request, Map.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(
            DataIntegrityViolationException ex,
            HttpServletRequest request
    ) {
        log.warn("Violacion de integridad en {}: {}",
                request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return construir(HttpStatus.CONFLICT,
                "No fue posible registrar la solicitud por un conflicto con los datos enviados",
                request, Map.of());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> manejarRecursoNoEncontrado(
            NoResourceFoundException ex,
            HttpServletRequest request
    ) {
        return construir(HttpStatus.NOT_FOUND,
                "El recurso solicitado no existe", request, Map.of());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarMetodoNoSoportado(
            HttpRequestMethodNotSupportedException ex,
            HttpServletRequest request
    ) {
        log.warn("Metodo no soportado en {}: {}", request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.METHOD_NOT_ALLOWED,
                "El metodo HTTP utilizado no esta permitido para este recurso",
                request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> manejarTipoContenidoNoSoportado(
            HttpMediaTypeNotSupportedException ex,
            HttpServletRequest request
    ) {
        log.warn("Tipo de contenido no soportado en {}: {}",
                request.getRequestURI(), ex.getMessage());
        return construir(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                "El Content-Type enviado no esta soportado. Use application/json",
                request, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> manejarParametroConTipoInvalido(
            MethodArgumentTypeMismatchException ex,
            HttpServletRequest request
    ) {
        log.warn("Parametro con formato invalido en {}: {}", request.getRequestURI(), ex.getName());
        return construir(HttpStatus.BAD_REQUEST,
                "El parametro '" + ex.getName() + "' tiene un formato invalido",
                request, Map.of());
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> manejarParametroFaltante(
            MissingServletRequestParameterException ex,
            HttpServletRequest request
    ) {
        log.warn("Parametro faltante en {}: {}", request.getRequestURI(), ex.getParameterName());
        return construir(HttpStatus.BAD_REQUEST,
                "El parametro '" + ex.getParameterName() + "' es obligatorio",
                request, Map.of());
    }

    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionDeParametros(
            HandlerMethodValidationException ex,
            HttpServletRequest request
    ) {
        Map<String, String> detalles = new LinkedHashMap<>();
        ex.getAllValidationResults().forEach(resultado -> {
            String parametro = resultado.getMethodParameter().getParameterName();
            resultado.getResolvableErrors().forEach(error ->
                    detalles.putIfAbsent(
                            parametro == null ? "parametro" : parametro,
                            error.getDefaultMessage()));
        });

        log.warn("Error de validacion de parametros en {}: {}", request.getRequestURI(), detalles);
        return construir(HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos invalidos", request, detalles);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorInesperado(
            Exception ex,
            HttpServletRequest request
    ) {
        log.error("Error no controlado en {}: {}", request.getRequestURI(), ex.getMessage(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrio un error inesperado. Por favor intente nuevamente",
                request, Map.of());
    }

    private void agregarDetalle(Map<String, String> detalles, FieldError error) {
        detalles.putIfAbsent(error.getField(), error.getDefaultMessage());
    }

    private ResponseEntity<ErrorResponse> construir(
            HttpStatus status,
            String mensaje,
            HttpServletRequest request,
            Map<String, String> detalles
    ) {
        ErrorResponse errorResponse = new ErrorResponse(
                Instant.now(),
                status.value(),
                status.getReasonPhrase(),
                mensaje,
                request.getRequestURI(),
                detalles
        );
        return ResponseEntity.status(status).body(errorResponse);
    }
}
