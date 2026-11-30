package com.crediya.auth.infrastructure.adapter.in.web.controller;

import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.domain.port.in.RegistrarUsuarioUseCase;
import com.crediya.auth.infrastructure.adapter.in.web.dto.CrearUsuarioRequest;
import com.crediya.auth.infrastructure.adapter.in.web.mapper.UsuarioWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada HTTP para usuarios.
 */
@RestController
@RequestMapping("/api/v1/usuarios")
@Tag(name = "Usuarios", description = "Registro de usuarios de CrediYa")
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
    @Operation(summary = "Registrar un nuevo solicitante")
    public ResponseEntity<UsuarioRegistradoResponse> registrar(@Valid @RequestBody CrearUsuarioRequest request) {
        log.info("Recibida solicitud de registro de usuario");
        UsuarioRegistradoResponse response =
                registrarUsuarioUseCase.registrar(usuarioWebMapper.aCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
