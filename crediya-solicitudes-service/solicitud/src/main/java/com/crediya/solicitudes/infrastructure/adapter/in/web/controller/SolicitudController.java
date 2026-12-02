package com.crediya.solicitudes.infrastructure.adapter.in.web.controller;

import com.crediya.solicitudes.application.dto.PaginaSolicitudesResponse;
import com.crediya.solicitudes.application.dto.SolicitudCreadaResponse;
import com.crediya.solicitudes.application.dto.SolicitudFiltroRequest;
import com.crediya.solicitudes.application.query.ListarSolicitudesQuery;
import com.crediya.solicitudes.domain.model.PaginaSolicitudes;
import com.crediya.solicitudes.domain.model.SolicitudRevisionDetalle;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.domain.port.in.ListarSolicitudesRevisionUseCase;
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
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/solicitud")
@Tag(name = "Solicitudes", description = "Registro y revision de solicitudes de préstamo de CrediYa")
@SecurityRequirement(name = "bearerAuth")
@Validated
public class SolicitudController {

    private static final Logger log = LoggerFactory.getLogger(SolicitudController.class);

    private final RegistrarSolicitudUseCase registrarSolicitudUseCase;
    private final ListarSolicitudesRevisionUseCase listarSolicitudesRevisionUseCase;
    private final SolicitudWebMapper solicitudWebMapper;
    private final UsuarioAutenticadoProvider usuarioAutenticadoProvider;

    public SolicitudController(
            RegistrarSolicitudUseCase registrarSolicitudUseCase,
            ListarSolicitudesRevisionUseCase listarSolicitudesRevisionUseCase,
            SolicitudWebMapper solicitudWebMapper,
            UsuarioAutenticadoProvider usuarioAutenticadoProvider
    ) {
        this.registrarSolicitudUseCase = registrarSolicitudUseCase;
        this.listarSolicitudesRevisionUseCase = listarSolicitudesRevisionUseCase;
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

    @GetMapping
    @PreAuthorize("hasRole('ASESOR')")
    @Operation(
            summary = "Listar solicitudes pendientes de revisión",
            description = "Devuelve de forma paginada las solicitudes en estado Pendiente de revisión, "
                    + "Rechazada o Revisión manual. Solo disponible para usuarios ASESOR."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de solicitudes para revisión"),
            @ApiResponse(responseCode = "400", description = "Filtros o paginación inválidos"),
            @ApiResponse(responseCode = "401", description = "Token ausente o inválido"),
            @ApiResponse(responseCode = "403", description = "El usuario autenticado no es ASESOR")
    })
    public ResponseEntity<PaginaSolicitudesResponse> listar(
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) String tipoPrestamo,
            @RequestParam(required = false)
            @Pattern(regexp = "^[0-9]{6,12}$",
                    message = "El campo 'documentoIdentidad' debe contener entre 6 y 12 digitos numericos")
            String documentoIdentidad,
            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "El campo 'pagina' no puede ser negativo")
            int pagina,
            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "El campo 'tamanio' debe ser mayor que cero")
            @Max(value = 100, message = "El campo 'tamanio' no puede superar 100")
            int tamanio
    ) {
        UsuarioAutenticado usuarioAutenticado = usuarioAutenticadoProvider.obtener();

        log.info("Recibida consulta de solicitudes para revision usuarioId={} estado={} tipoPrestamo={} documento={} pagina={} tamanio={}",
                usuarioAutenticado.id(), estado, tipoPrestamo,
                enmascararDocumento(documentoIdentidad), pagina, tamanio);

        SolicitudFiltroRequest filtro = new SolicitudFiltroRequest(
                estado, tipoPrestamo, documentoIdentidad, pagina, tamanio);
        ListarSolicitudesQuery query = solicitudWebMapper.aQuery(filtro);

        PaginaSolicitudes<SolicitudRevisionDetalle> paginaSolicitudes =
                listarSolicitudesRevisionUseCase.listar(query, usuarioAutenticado);

        PaginaSolicitudesResponse response = PaginaSolicitudesResponse.desde(paginaSolicitudes);

        log.info("Consulta de solicitudes para revision respondida usuarioId={} total={} pagina={} totalPaginas={}",
                usuarioAutenticado.id(), response.totalElementos(), response.pagina(), response.totalPaginas());

        return ResponseEntity.ok(response);
    }

    private String enmascararDocumento(String documento) {
        if (documento == null || documento.length() <= 4) {
            return "***";
        }
        return "*".repeat(documento.length() - 4) + documento.substring(documento.length() - 4);
    }
}
