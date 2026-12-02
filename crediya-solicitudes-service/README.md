# CrediYa - Microservicio de Solicitudes

Implementación de las historias **Registrar una solicitud de préstamo** (HU2), autenticación
con JWT (**HU3**) y **Listado de solicitudes para revisión manual** (HU4). Spring Boot
imperativo (Spring MVC), JPA y H2 local. No se usa WebFlux.

## Seguridad (HU3)

- Todos los endpoints requieren un token JWT emitido por el microservicio de autenticación:
  `Authorization: Bearer <token>`.
- Solo un usuario con rol `SOLICITANTE` (cliente) puede registrar solicitudes.
- El documento del cuerpo debe coincidir con el documento del token. Un cliente **no puede**
  crear solicitudes para otra persona.
- La validación se aplica en tres capas:
  1. Cadena de Spring Security (`POST /api/v1/solicitud` exige rol `SOLICITANTE`).
  2. `@PreAuthorize` en el controlador.
  3. Regla de negocio en `RegistrarSolicitudService` / `ReglasSolicitudDomainService`.
- Los errores de autenticación (401) y autorización (403) se devuelven con el mismo JSON
  uniforme del resto de la API.

El secreto JWT debe coincidir con el del microservicio de autenticación:

```yaml
crediya:
  security:
    jwt:
      secret: ${JWT_SECRET:crediya-jwt-secret-key-2026-change-me-in-production-please}
      expiration-minutes: ${JWT_EXPIRATION_MINUTES:60}
```

## Listado de solicitudes para revisión (HU4)

Un usuario con rol `ASESOR` puede consultar las solicitudes que requieren su decisión.

```http
GET /api/v1/solicitud?estado=PENDIENTE_DE_REVISION&tipoPrestamo=PERSONAL&documentoIdentidad=1234567890&pagina=0&tamanio=10
Authorization: Bearer <token>
```

### Parámetros de consulta

| Parámetro | Obligatorio | Descripción |
|---|---|---|
| `estado` | No | `PENDIENTE_DE_REVISION`, `RECHAZADA` o `REVISION_MANUAL`. Si se omite se devuelven los tres estados. |
| `tipoPrestamo` | No | Código del tipo de préstamo (`PERSONAL`, `VEHICULO`, etc.). |
| `documentoIdentidad` | No | Documento del solicitante (6 a 12 dígitos). |
| `pagina` | No | Página base 0. Valor por defecto `0`. |
| `tamanio` | No | Tamaño de página entre 1 y 100. Valor por defecto `10`. |

### Response `200 OK`

```json
{
  "contenido": [
    {
      "id": 1,
      "documentoIdentidad": "1234567890",
      "monto": 6000000,
      "plazoMeses": 24,
      "email": "cliente.prueba@crediya.com",
      "nombre": "Cliente Prueba",
      "tipoPrestamo": "LIBRE_INVERSION",
      "nombreTipoPrestamo": "Credito de libre inversion",
      "tasaInteres": 18.50,
      "estadoSolicitud": "PENDIENTE_DE_REVISION",
      "estadoDescripcion": "Pendiente de revisión",
      "salarioBase": 2500000,
      "deudaTotalMensualSolicitudesAprobadas": 191238.78,
      "fechaSolicitud": "2026-12-01T10:15:00"
    }
  ],
  "pagina": 0,
  "tamanio": 10,
  "totalElementos": 1,
  "totalPaginas": 1,
  "primera": true,
  "ultima": true
}
```

- La deuda mensual se calcula con amortización francesa sobre las solicitudes en estado
  `APROBADA` del mismo documento (monto, plazo y tasa del tipo de préstamo).
- La consulta se ordena por fecha de solicitud descendente y luego por id descendente.
- Los datos del solicitante (`nombre`, `email`, `salarioBase`) provienen del catálogo local
  de clientes, que en un despliegue distribuido se sincroniza desde el servicio de usuarios.

### Errores esperados

| Situación | HTTP |
|---|---|
| Token ausente, alterado o expirado | 401 |
| Usuario con rol distinto de `ASESOR` | 403 |
| `estado`, `documentoIdentidad`, `pagina` o `tamanio` inválidos | 400 |

## Endpoint de registro (HU2/HU3)

```http
POST /api/v1/solicitud
Authorization: Bearer <token>
Content-Type: application/json
```

### Request

```json
{
  "documentoIdentidad": "1234567890",
  "monto": 5000000,
  "plazoMeses": 24,
  "tipoPrestamo": "LIBRE_INVERSION"
}
```

También se aceptan los alias `documento_identidad`, `documento`, `monto_solicitado`,
`valor`, `plazo`, `plazo_meses`, `tipo_prestamo`, `tipoPrestamoId` y `tipo`.

### Response `201 Created`

```json
{
  "id": 1,
  "documentoIdentidad": "1234567890",
  "monto": 5000000,
  "plazoMeses": 24,
  "tipoPrestamo": "LIBRE_INVERSION",
  "nombreTipoPrestamo": "Credito de libre inversion",
  "estado": "PENDIENTE_DE_REVISION",
  "estadoDescripcion": "Pendiente de revisión",
  "fechaSolicitud": "2026-12-01T16:54:06.7022571",
  "mensaje": "Solicitud registrada correctamente. Estado inicial: Pendiente de revisión"
}
```

### Errores esperados

| Situación | HTTP |
|---|---|
| Token ausente, alterado o expirado | 401 |
| Usuario con rol distinto de `SOLICITANTE` | 403 |
| Documento distinto al del token | 403 |
| Datos inválidos | 400 |
| Cliente o tipo de préstamo inexistente | 404 |

## Validaciones

- `documentoIdentidad`: obligatorio, entre 6 y 12 dígitos numéricos, debe coincidir con el
  documento del token y debe existir un cliente activo en el catálogo local.
- `monto`: obligatorio, mayor que cero, máximo 1.000.000.000 y dos decimales.
- `plazoMeses`: obligatorio, entre 1 y 360 meses.
- `tipoPrestamo`: obligatorio y debe corresponder a un tipo de préstamo existente y activo.
  Se puede enviar el código (`LIBRE_INVERSION`) o el id numérico (`1`).
- La solicitud siempre se persiste en estado `PENDIENTE_DE_REVISION`
  ("Pendiente de revisión").

## Estados de la solicitud

| Código | Descripción | ¿Requiere revisión? |
|---|---|---|
| `PENDIENTE_DE_REVISION` | Pendiente de revisión | Sí |
| `RECHAZADA` | Rechazada | Sí |
| `REVISION_MANUAL` | Revisión manual | Sí |
| `APROBADA` | Aprobada | No (se usa para calcular la deuda) |

## Tipos de préstamo precargados

| Código | Nombre |
| --- | --- |
| `LIBRE_INVERSION` | Crédito de libre inversión |
| `VEHICULO` | Crédito de vehículo |
| `VIVIENDA` | Crédito de vivienda |
| `EDUCATIVO` | Crédito educativo |
| `PERSONAL` | Crédito personal |
| `MICROCREDITO` | Microcrédito |

## Clientes de prueba precargados

| Documento | Nombre | Salario base |
| --- | --- | --- |
| `1020304050` | Ana María Rodríguez | 4.500.000 |
| `1032456789` | Carlos Andrés Pérez | 6.200.000 |
| `1098765432` | Laura Sofía Gómez | 3.800.000 |
| `1234567890` | Cliente Prueba | 2.500.000 |

La migración `V4` también carga solicitudes de demostración en los tres estados de revisión
y dos solicitudes aprobadas para el cliente `1234567890`, de modo que el asesor ve la deuda
mensual calculada sin configurar datos adicionales.

> El usuario `cliente@crediya.com` del microservicio de autenticación tiene el documento
> `1234567890`, por lo que puede crear solicitudes para ese cliente sin configuración extra.

## Ejecución local

Requiere JDK 17 y Maven. Desde `crediya-solicitudes-service`:

```bash
mvn -pl solicitud spring-boot:run
```

O desde `crediya-solicitudes-service/solicitud`:

```bash
mvn spring-boot:run
```

La aplicación queda disponible en `http://localhost:8081`:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Consola H2: `http://localhost:8081/h2-console`
  - JDBC URL: `jdbc:h2:file:./data/crediya-solicitudes;AUTO_SERVER=TRUE`
  - Usuario: `sa`
  - Contraseña: vacía

La base de datos se crea automáticamente en `solicitud/data/` mediante Flyway.

## Prueba rápida (flujo completo)

1. Inicia el microservicio de autenticación (`http://localhost:8080`).
2. Inicia este microservicio (`http://localhost:8081`).
3. Obtén un token:

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/login \
  -H "Content-Type: application/json" \
  -d '{"correoElectronico":"cliente@crediya.com","clave":"Cliente123*"}' \
  | jq -r '.token')
```

4. Crea la solicitud:

```bash
curl -i -X POST http://localhost:8081/api/v1/solicitud \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Trace-Id: prueba-123" \
  -d '{"documentoIdentidad":"1234567890","monto":5000000,"plazoMeses":24,"tipoPrestamo":"LIBRE_INVERSION"}'
```

También puedes usar el frontend en `http://localhost:8080/`.

## Manejo de errores y trazabilidad

- Todos los errores se responden con un JSON uniforme
  (`timestamp`, `status`, `error`, `message`, `path`, `detalles`); nunca se exponen
  stack traces ni mensajes técnicos.
- Cada petición recibe o propaga la cabecera `X-Trace-Id`; el identificador se incluye
  en todos los logs gracias al `TraceIdFilter` y al MDC.
- Los documentos de identidad se enmascaran en los logs.

## Pruebas

```bash
mvn test
```

Incluye pruebas unitarias de reglas de negocio (incluidas las de rol y propiedad del
documento), del caso de uso de registro y del listado de revisión, del cálculo de deuda con
amortización francesa, del controlador (rol no cliente, documento ajeno, errores de
validación) y pruebas de integración con H2, Flyway y tokens JWT reales:

- `POST /api/v1/solicitud`: 401 sin token, 403 con rol incorrecto o documento ajeno, 201 con
  cliente válido.
- `GET /api/v1/solicitud`: 200 con token `ASESOR`, 401 sin token, 403 con `SOLICITANTE` o
  `ADMINISTRADOR`, filtros por estado y documento, deuda calculada y 400 para filtros o
  paginación inválidos.
