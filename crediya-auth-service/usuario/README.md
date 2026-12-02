# CrediYa - Microservicio de Autenticación (usuarios)

Microservicio para **registrar solicitantes** (HU1) e **iniciar sesión con JWT** (HU3).
Implementado con Spring Boot **imperativo** (Spring MVC + filtros servlet), sin WebFlux.

## Historias cubiertas

- **HU1** - Registrar usuarios en el sistema.
- **HU3** - Agregar autenticación al sistema:
  - `POST /api/v1/login` con correo y clave.
  - Emisión y validación de tokens JWT firmados (HMAC-SHA256).
  - Registro de usuarios protegido: solo `ADMINISTRADOR` o `ASESOR`.
  - Manejo centralizado de errores (400, 401, 403, 409, 500) sin filtrar detalles internos.
  - Frontend sencillo servido por el propio microservicio.
- **HU4** - Vista de revisión manual en el frontend (rol `ASESOR`):
  - Consume `GET /api/v1/solicitud` del microservicio de solicitudes.
  - Filtros por estado, tipo de préstamo y documento; paginación de 10 en 10.
  - Tabla con monto, plazo, email, nombre, tipo, tasa, estado, salario base y deuda mensual.

## Tecnologías

- Java 17
- Spring Boot 3.3.5 (Spring MVC **imperativo**, sin WebFlux)
- Spring Security (cadena de filtros, `@PreAuthorize`)
- Spring Data JPA + Hibernate
- Bean Validation (Jakarta Validation)
- Flyway (migraciones)
- H2 en archivo local (sin instalación)
- JJWT 0.12.6
- BCrypt (fuerza 12)
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito + AssertJ + MockMvc

## Arquitectura hexagonal

```
src/main/java/com/crediya/auth
├── domain/                 -> núcleo del negocio, SIN Spring ni JPA
│   ├── model/              -> Usuario, Rol, UsuarioAutenticado
│   ├── service/            -> reglas de validación
│   ├── exception/          -> errores de negocio
│   └── port/
│       ├── in/             -> RegistrarUsuarioUseCase, IniciarSesionUseCase
│       └── out/            -> repositorio, cifrado, JwtTokenPort
├── application/            -> orquesta los casos de uso (@Service, @Transactional)
│   ├── command/            -> datos de entrada
│   ├── dto/                -> datos de salida
│   └── service/            -> RegistrarUsuarioService, IniciarSesionService
└── infrastructure/         -> detalles técnicos intercambiables
    ├── adapter/in/web/     -> controllers, DTOs, mappers, manejo de errores
    ├── adapter/out/        -> JPA, entidad, repositorio, mapper, BCrypt, JWT
    └── config/             -> propiedades JWT, OpenAPI, traceId
```

Regla de oro: las flechas de dependencia apuntan **hacia el dominio**. El dominio nunca importa nada de `infrastructure`.

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

- **Frontend:** `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Consola H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:file:./data/crediya`
  - Usuario: `sa`
  - Contraseña: (vacía)

La base de datos se crea sola en `./data/crediya.mv.db` y **los datos persisten** entre reinicios.

## Usuarios de demostración

Flyway los crea automáticamente (migración `V3`):

| Correo | Clave | Rol | Documento |
|---|---|---|---|
| `admin@crediya.com` | `Admin123*` | `ADMINISTRADOR` | `1000000001` |
| `asesor@crediya.com` | `Asesor123*` | `ASESOR` | `1000000002` |
| `cliente@crediya.com` | `Cliente123*` | `SOLICITANTE` | `1234567890` |

> El documento del cliente coincide con el catálogo del microservicio de solicitudes,
> por lo que sirve para probar el flujo completo de préstamo.

## Endpoints

### POST /api/v1/login

Público. Valida correo y clave y devuelve un token JWT. Los intentos son **ilimitados**
(no se bloquea la cuenta). El mensaje de error siempre es el mismo para no revelar si el
correo existe.

```bash
curl -X POST http://localhost:8080/api/v1/login \
  -H "Content-Type: application/json" \
  -d '{
    "correoElectronico": "cliente@crediya.com",
    "clave": "Cliente123*"
  }'
```

Respuesta `200 OK`:

```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipoToken": "Bearer",
  "expiraEnSegundos": 3600,
  "expiraEn": "2026-12-02T21:00:00Z",
  "usuarioId": 3,
  "nombres": "Cliente",
  "correoElectronico": "cliente@crediya.com",
  "documentoIdentidad": "1234567890",
  "rol": "SOLICITANTE",
  "mensaje": "Sesion iniciada exitosamente"
}
```

Credenciales inválidas → `401 Unauthorized`:

```json
{
  "timestamp": "2026-12-02T15:00:00Z",
  "status": 401,
  "error": "Unauthorized",
  "message": "El correo electronico o la clave son incorrectos",
  "path": "/api/v1/login",
  "detalles": {}
}
```

### POST /api/v1/usuarios

Requiere `Authorization: Bearer <token>` con rol `ADMINISTRADOR` o `ASESOR`.
El usuario creado siempre tiene rol `SOLICITANTE`.

```bash
curl -X POST http://localhost:8080/api/v1/usuarios \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "nombres": "Ana Maria",
    "apellidos": "Perez Gomez",
    "fechaNacimiento": "1990-05-10",
    "direccion": "Calle 10 # 20-30",
    "telefono": "3001234567",
    "correoElectronico": "ana.perez@correo.com",
    "documentoIdentidad": "1020304050",
    "salarioBase": 2500000.00,
    "clave": "Clave123*"
  }'
```

Respuesta `201 Created`:

```json
{
  "id": 4,
  "nombres": "Ana Maria",
  "apellidos": "Perez Gomez",
  "correoElectronico": "ana.perez@correo.com",
  "documentoIdentidad": "1020304050",
  "rol": "SOLICITANTE",
  "mensaje": "Usuario registrado exitosamente"
}
```

## Reglas de negocio

- `nombres`, `apellidos`, `correo_electronico`, `documento_identidad`, `salario_base` y `clave` son obligatorios.
- `correo_electronico` debe tener formato válido y ser único (también a nivel de BD).
- `documento_identidad` debe tener entre 6 y 12 dígitos y ser único (también a nivel de BD).
- `salario_base` debe estar entre 0 y 15.000.000.
- `fecha_nacimiento` no puede ser futura.
- La clave debe tener entre 8 y 72 caracteres, al menos una letra y un número. Se guarda como hash BCrypt, nunca en texto plano.
- El correo se normaliza (trim + minúsculas) antes de guardarse.
- El rol asignado en el registro es siempre `SOLICITANTE`.

## Seguridad

- El token se firma con HMAC-SHA256 usando `crediya.security.jwt.secret`.
- `JWT_SECRET` debe ser **el mismo** en ambos microservicios. En producción se inyecta
  por variable de entorno; el valor por defecto solo sirve para local.
- Vigencia configurable con `JWT_EXPIRATION_MINUTES` (por defecto 60 minutos).
- El JWT incluye `sub` (correo), `uid`, `documento`, `rol`, `nombres`, `iat` y `exp`.
- La cadena de seguridad es *stateless*: no hay sesión HTTP ni formulario de Spring Security.
- CORS habilitado para orígenes locales (`http://localhost:*`, `http://127.0.0.1:*`).

### Errores controlados

| Situación | HTTP |
|---|---|
| Campos inválidos | 400 |
| JSON mal formado | 400 |
| Token ausente, alterado o expirado | 401 |
| Credenciales incorrectas | 401 |
| Rol sin permiso | 403 |
| Correo o documento duplicado | 409 |
| Recurso inexistente | 404 |
| Método HTTP no soportado | 405 |
| Error inesperado | 500 (mensaje genérico, detalle solo en logs) |

Nunca se devuelven stack traces ni mensajes internos de la base de datos.

## Frontend

El archivo `src/main/resources/static/index.html` (con `styles.css` y `app.js`) ofrece:

- Login con las credenciales de demostración.
- Visualización del usuario y del token JWT.
- Registro de clientes cuando el rol es `ADMINISTRADOR` o `ASESOR`.
- Creación de solicitudes de préstamo cuando el rol es `SOLICITANTE`.
- Listado de solicitudes para revisión cuando el rol es `ASESOR`, con filtros por estado,
  tipo de préstamo y documento, paginación y tabla con la deuda mensual del solicitante.
- Consola con la respuesta JSON o el error devuelto por la API.

Se sirve desde `http://localhost:8080/`. El microservicio de solicitudes debe estar en
`http://localhost:8081` para los flujos de préstamo y revisión.

## Tests

```powershell
.\mvnw.cmd test
```

Cubren:

- reglas de dominio (`ValidacionUsuarioDomainServiceTest`).
- registro, normalización y duplicados (`RegistrarUsuarioServiceTest`).
- login, clave incorrecta e intentos ilimitados (`IniciarSesionServiceTest`).
- contrato HTTP 201 / 400 / 401 / 409 (`UsuarioControllerTest`, `LoginControllerTest`).
- seguridad real con H2 y Flyway (`AuthSecurityIntegrationTest`): emisión de JWT,
  401 sin token, 403 con rol cliente, 201 con rol admin y login del usuario creado.

## Cambiar a MySQL local (opcional)

1. Añade el driver en `pom.xml`:

```xml
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>runtime</scope>
</dependency>
```

2. Crea `src/main/resources/application-mysql.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/crediya?createDatabaseIfNotExist=true
    username: root
    password: tu_password
  jpa:
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQLDialect
```

3. Ajusta las migraciones al dialecto MySQL o crea migraciones nuevas. Flyway no debe
   modificarse una vez aplicada en un entorno.

4. Ejecuta con el perfil: `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql`.

## Logs

Cada petición recibe un `traceId` (cabecera `X-Trace-Id`). El patrón de log lo imprime:

```
2026-11-30 10:15:22.431 INFO  [traceId=3f9a1c2b] c.c.a.a.s.RegistrarUsuarioService - Iniciando registro...
```

Los correos y documentos se enmascaran en los logs para no exponer datos personales.
