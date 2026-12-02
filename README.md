# Proyecto CrediYa

Sistema de solicitudes de préstamo compuesto por dos microservicios Spring Boot
**imperativos** (Spring MVC, sin WebFlux) con arquitectura hexagonal:

| Microservicio | Puerto | Responsabilidad |
|---|---|---|
| `crediya-auth-service/usuario` | `8080` | Registro de usuarios, inicio de sesión y emisión de JWT. Sirve además el frontend. |
| `crediya-solicitudes-service/solicitud` | `8081` | Registro de solicitudes y listado para revisión manual. |

## Historias implementadas

- **HU1** - Registrar usuarios en el sistema.
- **HU2** - Registrar una solicitud de préstamo.
- **HU3** - Agregar autenticación al sistema:
  - Login con correo y clave (`POST /api/v1/login`).
  - Tokens JWT firmados con HMAC-SHA256 y vigencia de 60 minutos.
  - Registro de usuarios restringido a `ADMINISTRADOR` y `ASESOR`.
  - Solicitudes de préstamo restringidas a clientes (`SOLICITANTE`) y a su propio documento.
  - Manejo uniforme de errores sin exponer detalles internos.
  - Frontend sencillo para operar todo el flujo.
- **HU4** - Listado de solicitudes para revisión manual:
  - `GET /api/v1/solicitud` paginado y filtrable, restringido a `ASESOR`.
  - Incluye datos del solicitante, tasa de interés, estado y deuda mensual de las
    solicitudes ya aprobadas (amortización francesa).
  - Vista de revisión en el frontend con filtros y paginación.

## Estructura

```
Proyecto-Java-CrediYa/
├── crediya-auth-service/usuario/          # autenticación + frontend estático
│   ├── src/main/java/com/crediya/auth/
│   │   ├── domain/                        # modelos, reglas, puertos, excepciones
│   │   ├── application/                   # casos de uso y DTOs
│   │   └── infrastructure/                # web, persistencia, seguridad, config
│   └── src/main/resources/
│       ├── db/migration/                  # V1, V2, V3 (Flyway)
│       └── static/                        # index.html, styles.css, app.js
└── crediya-solicitudes-service/solicitud/ # solicitudes de préstamo
    └── src/main/java/com/crediya/solicitudes/
        ├── domain/
        ├── application/
        └── infrastructure/                # web, persistencia, seguridad JWT, config
```

## Requisitos

- JDK 17
- Maven 3.9+ (o el wrapper `mvnw.cmd` incluido en el servicio de autenticación)

## Inicio rápido

Abre dos terminales.

**Terminal 1 - Autenticación (8080):**

```powershell
cd crediya-auth-service\usuario
.\mvnw.cmd spring-boot:run
```

**Terminal 2 - Solicitudes (8081):**

```powershell
cd crediya-solicitudes-service\solicitud
mvn spring-boot:run
```

Luego abre el frontend en **http://localhost:8080/**.

## Usuarios de demostración

| Correo | Clave | Rol | Documento |
|---|---|---|---|
| `admin@crediya.com` | `Admin123*` | `ADMINISTRADOR` | `1000000001` |
| `asesor@crediya.com` | `Asesor123*` | `ASESOR` | `1000000002` |
| `cliente@crediya.com` | `Cliente123*` | `SOLICITANTE` | `1234567890` |

El cliente de demostración puede crear solicitudes para el documento `1234567890`, que ya
existe en el catálogo del microservicio de solicitudes.

## Flujo de uso

1. Inicia sesión con un usuario.
2. Si el rol es `ADMINISTRADOR` o `ASESOR`, el frontend habilita el **registro de clientes**.
3. Si el rol es `SOLICITANTE`, el frontend habilita la **solicitud de préstamo** con el
   documento del usuario autenticado.
4. Si el rol es `ASESOR`, el frontend habilita el **listado de solicitudes para revisión**
   con filtros por estado, tipo de préstamo y documento, y paginación.
5. La respuesta de cada operación se muestra en la consola inferior.

## Documentación y pruebas

- Swagger autenticación: `http://localhost:8080/swagger-ui.html`
- Swagger solicitudes: `http://localhost:8081/swagger-ui.html`
- Pruebas:

```powershell
cd crediya-auth-service\usuario;        .\mvnw.cmd test
cd crediya-solicitudes-service\solicitud; mvn test
```

Cada servicio tiene su propio README con el detalle de endpoints, reglas de negocio,
configuración JWT y errores controlados.

## Configuración JWT

Ambos servicios comparten el mismo secreto:

```yaml
crediya:
  security:
    jwt:
      secret: ${JWT_SECRET:crediya-jwt-secret-key-2026-change-me-in-production-please}
      expiration-minutes: ${JWT_EXPIRATION_MINUTES:60}
```

En un entorno real:

- Define `JWT_SECRET` con al menos 32 bytes aleatorios e idéntico en ambos servicios.
- No uses el valor por defecto incluido para desarrollo.
- Restringe los orígenes CORS a los dominios reales del frontend.
