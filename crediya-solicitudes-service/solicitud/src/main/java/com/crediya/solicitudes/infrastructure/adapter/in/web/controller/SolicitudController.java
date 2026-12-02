package com.crediya.solicitudes.infrastructure.adapter.in.web.controller;

import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.domain.port.in.RegistrarSolicitudUseCase;
import com.crediya.solicitudes.infrastructure.adapter.in.web.dto.CrearSolicitudRequest;
import com.crediya.solicitudes.infrastructure.adapter.in.web.mapper.SolicitudWebMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

@RestController
@RequestMapping("/api/v1/solicitud")
@Tag(name = "Solicitudes", description = "Registro de solicitudes de préstamo de CrediYa")
public class SolicitudController {

    private static final Logger log = LoggerFactory.getLogger(SolicitudController.class);

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private final SolicitudWebMapper solicitudWebMapper;

    public SolicitudController(
            RegistrarSolicitudUseCase registrarSolicitudUseCase,
            SolicitudWebMapper solicitudWebMapper
    ) {
        this.registrarSolicitudUseCase = registrarSolicitudUseCase;
        this.solicitudWebMapper = solicitudWebMapper;
    }

    @PostMapping
    @Operation(
            summary = "Registrar una solicitud de préstamo",
            description = "Valida el cliente y el tipo de préstamo, y registra la solicitud "
                    + "en estado Pendiente de revisión."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Solicitud registrada correctamente"),
            @ApiResponse(responseCode = "400", description = "Datos de la solicitud inválidos"),
            @ApiResponse(responseCode = "404", description = "Cliente o tipo de préstamo no encontrado")
    })
    public ResponseEntity<SolicitudCreadaResponse> registrar(
            @Valid @RequestBody CrearSolicitudRequest request
    ) {
        log.info("Recibida solicitud de prestamo para documento={}",
                enmascararDocumento(request.documentoIdentidad()));

        SolicitudCreadaResponse response = registrarSolicitudUseCase
                .registrar(solicitudWebMapper.aCommand(request));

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
