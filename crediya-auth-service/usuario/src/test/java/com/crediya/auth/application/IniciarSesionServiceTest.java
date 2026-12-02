package com.crediya.auth.application;

import com.crediya.auth.application.command.IniciarSesionCommand;
import com.crediya.auth.application.dto.SesionIniciadaResponse;
import com.crediya.auth.application.service.IniciarSesionService;
import com.crediya.auth.domain.exception.CredencialesInvalidasException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.port.out.JwtTokenPort;
import com.crediya.auth.domain.port.out.PasswordEncoderPort;
import com.crediya.auth.domain.port.out.UsuarioRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IniciarSesionServiceTest {

    private static final String CORREO = "cliente@crediya.com";
    private static final String CLAVE = "Cliente123*";
    private static final String HASH = "$2a$12$hashRealSimuladoParaLaPrueba";

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @Mock
    private JwtTokenPort jwtTokenPort;

    private IniciarSesionService service;

    @BeforeEach
    void setUp() {
        service = new IniciarSesionService(usuarioRepository, passwordEncoderPort, jwtTokenPort);
    }

    private Usuario usuario() {
        return new Usuario(
                7L,
                "Cliente",
                "Prueba",
                LocalDate.of(1995, 9, 10),
                "Calle 10 # 20-30",
                "3000000003",
                CORREO,
                "1234567890",
                new BigDecimal("2500000.00"),
                HASH,
                Rol.SOLICITANTE
        );
    }

    @Test
    void iniciaSesionConCredencialesValidasYGeneraToken() {
        Usuario usuario = usuario();
        when(usuarioRepository.buscarPorCorreoElectronico(CORREO))
                .thenReturn(Optional.of(usuario));
        when(passwordEncoderPort.coincide(CLAVE, HASH)).thenReturn(true);
        when(jwtTokenPort.generarToken(usuario)).thenReturn("token.jwt.firmado");
        when(jwtTokenPort.expiracionEnSegundos()).thenReturn(3600L);

        SesionIniciadaResponse response = service.iniciarSesion(
                new IniciarSesionCommand("  Cliente@Crediya.com  ", CLAVE));

        assertThat(response.token()).isEqualTo("token.jwt.firmado");
        assertThat(response.tipoToken()).isEqualTo("Bearer");
        assertThat(response.expiraEnSegundos()).isEqualTo(3600L);
        assertThat(response.expiraEn()).isNotNull();
        assertThat(response.usuarioId()).isEqualTo(7L);
        assertThat(response.documentoIdentidad()).isEqualTo("1234567890");
        assertThat(response.rol()).isEqualTo("SOLICITANTE");
        assertThat(response.correoElectronico()).isEqualTo(CORREO);

        verify(usuarioRepository).buscarPorCorreoElectronico(CORREO);
    }

    @Test
    void rechazaCorreoInexistenteSinRevelarElMotivo() {
        when(usuarioRepository.buscarPorCorreoElectronico(CORREO)).thenReturn(Optional.empty());

        CredencialesInvalidasException ex = assertThrows(CredencialesInvalidasException.class,
                () -> service.iniciarSesion(new IniciarSesionCommand(CORREO, CLAVE)));

        assertThat(ex.getMessage()).contains("correo electronico o la clave");
        verify(passwordEncoderPort).coincide(anyString(), anyString());
        verify(jwtTokenPort, never()).generarToken(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rechazaClaveIncorrecta() {
        when(usuarioRepository.buscarPorCorreoElectronico(CORREO))
                .thenReturn(Optional.of(usuario()));
        when(passwordEncoderPort.coincide(CLAVE, HASH)).thenReturn(false);

        assertThrows(CredencialesInvalidasException.class,
                () -> service.iniciarSesion(new IniciarSesionCommand(CORREO, CLAVE)));

        verify(jwtTokenPort, never()).generarToken(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void permiteIntentosIlimitados() {
        Usuario usuario = usuario();
        when(usuarioRepository.buscarPorCorreoElectronico(CORREO))
                .thenReturn(Optional.of(usuario));
        // Cinco intentos fallidos seguidos de uno correcto: no hay bloqueo.
        when(passwordEncoderPort.coincide(CLAVE, HASH))
                .thenReturn(false, false, false, false, false, true);
        when(jwtTokenPort.generarToken(usuario)).thenReturn("token.jwt.firmado");
        when(jwtTokenPort.expiracionEnSegundos()).thenReturn(3600L);

        for (int intento = 0; intento < 5; intento++) {
            assertThrows(CredencialesInvalidasException.class,
                    () -> service.iniciarSesion(new IniciarSesionCommand(CORREO, CLAVE)));
        }

        SesionIniciadaResponse response =
                service.iniciarSesion(new IniciarSesionCommand(CORREO, CLAVE));

        assertThat(response.token()).isEqualTo("token.jwt.firmado");
    }

    @Test
    void rechazaDatosDeEntradaVacios() {
        assertThrows(DatoInvalidoException.class,
                () -> service.iniciarSesion(new IniciarSesionCommand(" ", CLAVE)));
        assertThrows(DatoInvalidoException.class,
                () -> service.iniciarSesion(new IniciarSesionCommand(CORREO, " ")));
        assertThrows(DatoInvalidoException.class,
                () -> service.iniciarSesion(null));

        verifyNoInteractions(usuarioRepository, passwordEncoderPort, jwtTokenPort);
    }
}
