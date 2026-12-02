package com.crediya.auth.application;

import com.crediya.auth.application.command.RegistrarUsuarioCommand;
import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.application.service.RegistrarUsuarioService;
import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.exception.DocumentoDuplicadoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.port.out.PasswordEncoderPort;
import com.crediya.auth.domain.port.out.UsuarioRepositoryPort;
import com.crediya.auth.domain.service.ValidacionUsuarioDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioServiceTest {

    private static final String CORREO = "ana@correo.com";
    private static final String DOCUMENTO = "1234567890";
    private static final String CLAVE = "Clave123*";
    private static final String HASH = "$2a$12$hashSimuladoParaLasPruebas";

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    private RegistrarUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarUsuarioService(
                usuarioRepository,
                new ValidacionUsuarioDomainService(),
                passwordEncoderPort
        );
        lenient().when(passwordEncoderPort.encriptar(anyString())).thenReturn(HASH);
    }

    private RegistrarUsuarioCommand command(String nombres, String correo) {
        return new RegistrarUsuarioCommand(
                nombres,
                "Perez Gomez",
                LocalDate.of(1990, 5, 10),
                "Calle 10 # 20-30",
                "3001234567",
                correo,
                DOCUMENTO,
                new BigDecimal("2500000.00"),
                CLAVE
        );
    }

    private Usuario usuarioGuardado(Usuario recibido) {
        return new Usuario(1L, recibido.nombres(), recibido.apellidos(),
                recibido.fechaNacimiento(), recibido.direccion(), recibido.telefono(),
                recibido.correoElectronico(), recibido.documentoIdentidad(),
                recibido.salarioBase(), recibido.claveHash(), recibido.rol());
    }

    @Test
    void registraUnUsuarioCorrectamente() {
        when(usuarioRepository.existePorCorreoElectronico(CORREO)).thenReturn(false);
        when(usuarioRepository.existePorDocumentoIdentidad(DOCUMENTO)).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class)))
                .thenAnswer(invocation -> usuarioGuardado(invocation.getArgument(0)));

        UsuarioRegistradoResponse response = service.registrar(command("Ana Maria", CORREO));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nombres()).isEqualTo("Ana Maria");
        assertThat(response.correoElectronico()).isEqualTo(CORREO);
        assertThat(response.documentoIdentidad()).isEqualTo(DOCUMENTO);
        assertThat(response.rol()).isEqualTo("SOLICITANTE");
    }

    @Test
    void cifraLaClaveAntesDeGuardarla() {
        when(usuarioRepository.existePorCorreoElectronico(CORREO)).thenReturn(false);
        when(usuarioRepository.existePorDocumentoIdentidad(DOCUMENTO)).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class)))
                .thenAnswer(invocation -> usuarioGuardado(invocation.getArgument(0)));

        service.registrar(command("Ana Maria", CORREO));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(captor.capture());

        verify(passwordEncoderPort).encriptar(CLAVE);
        assertThat(captor.getValue().claveHash()).isEqualTo(HASH);
        assertThat(captor.getValue().claveHash()).isNotEqualTo(CLAVE);
    }

    @Test
    void normalizaEspaciosYMayusculasDelCorreo() {
        when(usuarioRepository.existePorCorreoElectronico(CORREO)).thenReturn(false);
        when(usuarioRepository.existePorDocumentoIdentidad(DOCUMENTO)).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class)))
                .thenAnswer(invocation -> usuarioGuardado(invocation.getArgument(0)));

        service.registrar(command("  Ana Maria  ", "  ANA@Correo.COM  "));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(captor.capture());
        assertThat(captor.getValue().nombres()).isEqualTo("Ana Maria");
        assertThat(captor.getValue().correoElectronico()).isEqualTo(CORREO);
        assertThat(captor.getValue().rol()).isEqualTo(Rol.SOLICITANTE);
    }

    @Test
    void rechazaCorreoDuplicadoYNoGuarda() {
        when(usuarioRepository.existePorCorreoElectronico(CORREO)).thenReturn(true);

        assertThrows(CorreoDuplicadoException.class,
                () -> service.registrar(command("Ana Maria", CORREO)));

        verify(usuarioRepository, never()).guardar(any(Usuario.class));
    }

    @Test
    void rechazaDocumentoDuplicadoYNoGuarda() {
        when(usuarioRepository.existePorCorreoElectronico(CORREO)).thenReturn(false);
        when(usuarioRepository.existePorDocumentoIdentidad(DOCUMENTO)).thenReturn(true);

        assertThrows(DocumentoDuplicadoException.class,
                () -> service.registrar(command("Ana Maria", CORREO)));

        verify(usuarioRepository, never()).guardar(any(Usuario.class));
    }

    @Test
    void rechazaDatosInvalidosAntesDeConsultarElRepositorio() {
        RegistrarUsuarioCommand invalido = new RegistrarUsuarioCommand(
                "", "Perez", null, null, null, "correo-invalido",
                "123", new BigDecimal("20000000"), "corta");

        assertThrows(DatoInvalidoException.class, () -> service.registrar(invalido));

        verifyNoInteractions(usuarioRepository);
    }
}
