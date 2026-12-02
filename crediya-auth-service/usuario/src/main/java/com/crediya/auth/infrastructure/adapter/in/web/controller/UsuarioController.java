package com.crediya.auth.infrastructure.adapter.in.web.controller;

import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.domain.port.in.RegistrarUsuarioUseCase;
import com.crediya.auth.infrastructure.adapter.in.web.dto.CrearUsuarioRequest;
import com.crediya.auth.infrastructure.adapter.in.web.mapper.UsuarioWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada HTTP para usuarios.
 *
 * <p>El registro solo puede ser invocado por un ADMINISTRADOR o un ASESOR.
 * La restriccion se aplica en la cadena de seguridad y se refuerza con
 * {@code @PreAuthorize} para no depender de una sola capa.</p>
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Registro de usuarios de CrediYa")
@SecurityRequirement(name = "bearerAuth")
public class UsuarioController {

    private static final Logger log = LoggerFactory.getLogger(UsuarioController.class);

    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;
    private final UsuarioWebMapper usuarioWebMapper;

    public UsuarioController(RegistrarUsuarioUseCase registrarUsuarioUseCase,
                             UsuarioWebMapper usuarioWebMapper) {
        this.registrarUsuarioUseCase = registrarUsuarioUseCase;
        this.usuarioWebMapper = usuarioWebMapper;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'ASESOR')")
    @Operation(
            summary = "Registrar un nuevo solicitante",
            description = "Requiere un token JWT de un usuario con rol ADMINISTRADOR o ASESOR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario registrado correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos del usuario invalidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o invalido"),
            @ApiResponse(responseCode = "403", description = "El usuario autenticado no es ADMINISTRADOR ni ASESOR"),
            @ApiResponse(responseCode = "409", description = "Correo o documento ya registrado")
    })
    public ResponseEntity<UsuarioRegistradoResponse> registrar(@Valid @RequestBody CrearUsuarioRequest request) {
        log.info("Recibida solicitud de registro de usuario");
        UsuarioRegistradoResponse response =
                registrarUsuarioUseCase.registrar(usuarioWebMapper.aCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
