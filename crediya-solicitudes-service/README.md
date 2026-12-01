# CrediYa - Microservicio de Solicitudes

Implementación de la historia **Registrar una solicitud de préstamo** con Spring Boot
imperativo (Spring MVC), JPA y una base de datos H2 local. No se usa WebFlux.

## Endpoint

```http
POST /api/v1/solicitud
Content-Type: application/json
```

### Request

```json
{
  "documentoIdentidad": "1020304050",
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
  "documentoIdentidad": "1020304050",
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

## Validaciones

- `documentoIdentidad`: obligatorio, entre 6 y 12 dígitos numéricos y debe existir un
  cliente activo en el catálogo local.
- `monto`: obligatorio, mayor que cero, máximo 1.000.000.000 y dos decimales.
- `plazoMeses`: obligatorio, entre 1 y 360 meses.
- `tipoPrestamo`: obligatorio y debe corresponder a un tipo de préstamo existente y activo.
  Se puede enviar el código (`LIBRE_INVERSION`) o el id numérico (`1`).
- La solicitud siempre se persiste en estado `PENDIENTE_DE_REVISION`
  ("Pendiente de revisión").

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

| Documento | Nombre |
| --- | --- |
| `1020304050` | Ana María Rodríguez |
| `1032456789` | Carlos Andrés Pérez |
| `1098765432` | Laura Sofía Gómez |
| `1234567890` | Cliente Prueba |

## Ejecución local

Requiere JDK 17 y Maven. Desde `crediya-solicitudes-service`:

```bash
mvn -pl solicitud spring-boot:run
```

O desde `crediya-solicitudes-service/solicitud`:

```bash
mvn spring-boot:run
```

Si las dependencias ya están en el repositorio Maven local, se puede agregar `-o`
para compilar sin conexión.

La aplicación queda disponible en `http://localhost:8081`:

- Swagger UI: `http://localhost:8081/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8081/v3/api-docs`
- Consola H2: `http://localhost:8081/h2-console`
  - JDBC URL: `jdbc:h2:file:./data/crediya-solicitudes;AUTO_SERVER=TRUE`
  - Usuario: `sa`
  - Contraseña: vacía

La base de datos se crea automáticamente en `solicitud/data/` mediante Flyway.

## Prueba rápida

```bash
curl -i -X POST http://localhost:8081/api/v1/solicitud \
  -H "Content-Type: application/json" \
  -H "X-Trace-Id: prueba-123" \
  -d '{"documentoIdentidad":"1020304050","monto":5000000,"plazoMeses":24,"tipoPrestamo":"LIBRE_INVERSION"}'
```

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

Incluye pruebas unitarias de reglas de negocio, del caso de uso, del controlador y una
prueba de integración con H2 y Flyway.
