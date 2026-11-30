# CrediYa - Microservicio de Autenticación (usuarios)

Microservicio para registrar solicitantes. Historia de usuario 1: **Registrar usuarios en el sistema**.

## Tecnologías

- Java 17
- Spring Boot 3.3.5 (Spring MVC **imperativo**, sin WebFlux)
- Spring Data JPA + Hibernate
- Bean Validation (Jakarta Validation)
- Flyway (migraciones)
- H2 en archivo local (sin instalación)
- springdoc-openapi (Swagger UI)
- JUnit 5 + Mockito + AssertJ + MockMvc

## Arquitectura hexagonal

```
src/main/java/com/crediya/auth
├── domain/                 -> núcleo del negocio, SIN Spring ni JPA
│   ├── model/              -> Usuario, Rol
│   ├── service/            -> reglas de validación
│   ├── exception/          -> errores de negocio
│   └── port/
│       ├── in/             -> casos de uso (RegistrarUsuarioUseCase)
│       └── out/            -> contratos de salida (repositorio, cifrado)
├── application/            -> orquesta el caso de uso (@Service, @Transactional)
│   ├── command/            -> datos de entrada
│   ├── dto/                -> datos de salida
│   └── service/            -> RegistrarUsuarioService
└── infrastructure/         -> detalles técnicos intercambiables
    ├── adapter/in/web/     -> controller, DTOs, mapper, manejo de errores
    ├── adapter/out/        -> JPA, entidad, repositorio, mapper, BCrypt
    └── config/             -> beans, OpenAPI, traceId
```

Regla de oro: las flechas de dependencia apuntan **hacia el dominio**. El dominio nunca importa nada de `infrastructure`.

## Herramientas instaladas en este equipo

| Herramienta | Versión | Ubicación |
|---|---|---|
| Temurin JDK | 17.0.21 | `C:\Users\Usuario\dev-tools\jdk-17` |
| Apache Maven | 3.9.9 | `C:\Users\Usuario\dev-tools\maven` |

También se configuró:

- `JAVA_HOME` a nivel de usuario apuntando al JDK 17.
- `C:\Users\Usuario\dev-tools\maven\bin` dentro del `PATH` del usuario.
- El **Maven Wrapper** del proyecto (`.mvn`, `mvnw`, `mvnw.cmd`).

> Abre una terminal **nueva** para que Windows tome las variables de entorno.
> Si `java -version` sigue mostrando 1.8, es porque el PATH del sistema tiene
> prioridad; Maven usará igualmente el JDK 17 gracias a `JAVA_HOME`.
>
> Para ejecutar el `.jar` directamente, usa el Java 17 explícitamente:
> `%JAVA_HOME%\bin\java.exe -jar target\usuario-0.0.1-SNAPSHOT.jar`.

Comprueba el entorno:

```powershell
java -version
mvn -version
.\mvnw.cmd -v
```

Si prefieres no depender de la instalación global, usa siempre el wrapper:
`.\mvnw.cmd` (Windows) o `./mvnw` (Linux/Mac). La primera vez descarga Maven 3.9.9.

## Ejecutar

```powershell
.\mvnw.cmd spring-boot:run
```

La aplicación arranca en `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Consola H2: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:file:./data/crediya`
  - Usuario: `sa`
  - Contraseña: (vacía)

La base de datos se crea sola en `./data/crediya.mv.db` y **los datos persisten** entre reinicios.

## Endpoint

### POST /api/v1/usuarios

```bash
curl -X POST http://localhost:8080/api/v1/usuarios \
  -H "Content-Type: application/json" \
  -d '{
    "nombres": "Ana Maria",
    "apellidos": "Perez Gomez",
    "fechaNacimiento": "1990-05-10",
    "direccion": "Calle 10 # 20-30",
    "telefono": "3001234567",
    "correoElectronico": "ana.perez@correo.com",
    "salarioBase": 2500000.00
  }'
```

Respuesta `201 Created`:

```json
{
  "id": 1,
  "nombres": "Ana Maria",
  "apellidos": "Perez Gomez",
  "correoElectronico": "ana.perez@correo.com",
  "rol": "SOLICITANTE",
  "mensaje": "Usuario registrado exitosamente"
}
```

### Errores controlados

| Situación | HTTP | Cuerpo |
|---|---|---|
| Campos inválidos | 400 | `message` + `detalles` por campo |
| Correo duplicado | 409 | mensaje claro |
| JSON mal formado | 400 | mensaje genérico |
| Error inesperado | 500 | mensaje genérico (el detalle va al log) |

Nunca se devuelven stack traces ni mensajes internos de la base de datos.

## Reglas de negocio

- `nombres`, `apellidos`, `correo_electronico` y `salario_base` son obligatorios.
- `correo_electronico` debe tener formato válido y ser único (también a nivel de BD).
- `salario_base` debe estar entre 0 y 15.000.000.
- `fecha_nacimiento` no puede ser futura.
- El correo se normaliza (trim + minúsculas) antes de guardarse.
- El rol asignado en este registro es siempre `SOLICITANTE`.

## Tests

```powershell
.\mvnw.cmd test
```

Cubren:

- reglas de dominio (`ValidacionUsuarioDomainServiceTest`)
- caso de uso, normalización y correo duplicado (`RegistrarUsuarioServiceTest`)
- contrato HTTP 201 / 400 / 409 (`UsuarioControllerTest`)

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

3. Ajusta la migración `V1` al dialecto MySQL (`BIGINT AUTO_INCREMENT PRIMARY KEY`)
   o crea una migración nueva. Flyway no debe modificarse una vez aplicada en un entorno.

4. Ejecuta con el perfil: `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=mysql`.

## Logs

Cada petición recibe un `traceId` (cabecera `X-Trace-Id`). El patrón de log lo imprime:

```
2026-11-30 10:15:22.431 INFO  [traceId=3f9a1c2b] c.c.a.a.s.RegistrarUsuarioService - Iniciando registro...
```

Los correos se enmascaran en los logs (`a***@correo.com`) para no exponer datos personales.
