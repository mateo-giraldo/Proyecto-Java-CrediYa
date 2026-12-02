package com.crediya.solicitudes.infrastructure.adapter.in.web.controller;

import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import com.crediya.solicitudes.infrastructure.adapter.in.web.dto.CrearSolicitudRequest;
import com.crediya.solicitudes.infrastructure.adapter.in.web.mapper.SolicitudWebMapper;
import com.crediya.solicitudes.infrastructure.adapter.in.web.security.UsuarioAutenticadoProvider;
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

@RestController
@RequestMapping("/api/v1/solicitud")
@Tag(name = "Solicitudes", description = "Registro de solicitudes de préstamo de CrediYa")
@SecurityRequirement(name = "bearerAuth")
public class SolicitudController {

    private static final Logger log = LoggerFactory.getLogger(SolicitudController.class);

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private final SolicitudWebMapper solicitudWebMapper;
    private final UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    public SolicitudController(
            RegistrarSolicitudUseCase registrarSolicitudUseCase,
            SolicitudWebMapper solicitudWebMapper,
            UsuarioAutenticadoProvider usuarioAutenticadoProvider
    ) {
        this.registrarSolicitudUseCase = registrarSolicitudUseCase;
        this.solicitudWebMapper = solicitudWebMapper;
        this.usuarioAutenticadoProvider = usuarioAutenticadoProvider;
    }

    @PostMapping
    @PreAuthorize("hasRole('SOLICITANTE')")
    @Operation(
            summary = "Registrar una solicitud de préstamo",
            description = "Requiere token JWT de un cliente (SOLICITANTE). El documento enviado "
                    + "debe coincidir con el documento del usuario autenticado."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitud registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la solicitud inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "El usuario no es cliente o intenta usar otro documento"),
            @ApiResponse(responseCode = "404", description = "Cliente o tipo de préstamo no encontrado")
    })
    public ResponseEntity<SolicitudCreadaResponse> registrar(
            @Valid @RequestBody CrearSolicitudRequest request
    ) {
        UsuarioAutenticado usuarioAutenticado = usuarioAutenticadoProvider.obtener();

        log.info("Recibida solicitud de prestamo para documento={} usuarioId={}",
                enmascararDocumento(request.documentoIdentidad()), usuarioAutenticado.id());

        SolicitudCreadaResponse response = registrarSolicitudUseCase
                .registrar(solicitudWebMapper.aCommand(request), usuarioAutenticado);

        log.info("Solicitud de prestamo respondida id={} estado={}",
                response.id(), response.estado());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
