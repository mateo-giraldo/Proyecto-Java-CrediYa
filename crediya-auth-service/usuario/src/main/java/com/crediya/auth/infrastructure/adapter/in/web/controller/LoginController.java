package com.crediya.auth.infrastructure.adapter.in.web.controller;

import com.crediya.auth.application.dto.SesionIniciadaResponse;
import com.crediya.auth.domain.port.in.IniciarSesionUseCase;
import com.crediya.auth.infrastructure.adapter.in.web.dto.LoginRequest;
import com.crediya.auth.infrastructure.adapter.in.web.mapper.LoginWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada HTTP para el inicio de sesion.
 */
@RestController
@RequestMapping("/api/v1")
@Tag(name = "Autenticacion", description = "Inicio de sesion y emision de tokens JWT")
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    private final IniciarSesionUseCase iniciarSesionUseCase;
    private final LoginWebMapper loginWebMapper;

    public LoginController(IniciarSesionUseCase iniciarSesionUseCase,
                           LoginWebMapper loginWebMapper) {
        this.iniciarSesionUseCase = iniciarSesionUseCase;
        this.loginWebMapper = loginWebMapper;
    }

    @PostMapping("/login")
    @Operation(
            summary = "Iniciar sesion",
            description = "Valida correo y clave. Devuelve un token JWT con el rol del usuario. "
                    + "El numero de intentos es ilimitado y los errores no revelan si el correo existe."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesion iniciada correctamente"),
            @ApiResponse(responseCode = "400", description = "Correo o clave ausentes o con formato invalido"),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas")
    })
    public ResponseEntity<SesionIniciadaResponse> iniciarSesion(
            @Valid @RequestBody LoginRequest request) {
        log.info("Recibida solicitud de inicio de sesion correo={}",
                enmascararCorreo(request.correoElectronico()));

        SesionIniciadaResponse response = iniciarSesionUseCase
                .iniciarSesion(loginWebMapper.aCommand(request));

        return ResponseEntity.ok(response);
    }

    private String enmascararCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return "sin-correo";
        }
        int posicionArroba = correo.indexOf('@');
        if (posicionArroba <= 1) {
            return "***";
        }
        return correo.charAt(0) + "***" + correo.substring(posicionArroba);
    }
}
