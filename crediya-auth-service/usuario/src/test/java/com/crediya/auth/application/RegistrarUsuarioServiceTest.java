package com.crediya.auth.application;

import com.crediya.auth.application.command.RegistrarUsuarioCommand;
import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.application.service.RegistrarUsuarioService;
import com.crediya.auth.domain.exception.CorreoDuplicadoException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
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
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioServiceTest {

    @Mock
    private UsuarioRepositoryPort usuarioRepository;

    private RegistrarUsuarioService service;

    @BeforeEach
    void setUp() {
        service = new RegistrarUsuarioService(usuarioRepository, new ValidacionUsuarioDomainService());
    }

    private RegistrarUsuarioCommand command(String nombres, String correo) {
        return new RegistrarUsuarioCommand(
                nombres,
                "Perez Gomez",
                LocalDate.of(1990, 5, 10),
                "Calle 10 # 20-30",
                "3001234567",
                correo,
                new BigDecimal("2500000.00")
        );
    }

    @Test
    void registraUnUsuarioCorrectamente() {
        when(usuarioRepository.existePorCorreoElectronico("ana@correo.com")).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario recibido = invocation.getArgument(0);
            return new Usuario(1L, recibido.nombres(), recibido.apellidos(),
                    recibido.fechaNacimiento(), recibido.direccion(), recibido.telefono(),
                    recibido.correoElectronico(), recibido.salarioBase(), recibido.rol());
        });

        UsuarioRegistradoResponse response = service.registrar(command("Ana Maria", "ana@correo.com"));

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.nombres()).isEqualTo("Ana Maria");
        assertThat(response.correoElectronico()).isEqualTo("ana@correo.com");
        assertThat(response.rol()).isEqualTo("SOLICITANTE");
    }

    @Test
    void normalizaEspaciosYMayusculasDelCorreo() {
        when(usuarioRepository.existePorCorreoElectronico("ana@correo.com")).thenReturn(false);
        when(usuarioRepository.guardar(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario recibido = invocation.getArgument(0);
            return new Usuario(1L, recibido.nombres(), recibido.apellidos(),
                    recibido.fechaNacimiento(), recibido.direccion(), recibido.telefono(),
                    recibido.correoElectronico(), recibido.salarioBase(), recibido.rol());
        });

        service.registrar(command("  Ana Maria  ", "  ANA@Correo.COM  "));

        ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).guardar(captor.capture());
        assertThat(captor.getValue().nombres()).isEqualTo("Ana Maria");
        assertThat(captor.getValue().correoElectronico()).isEqualTo("ana@correo.com");
        assertThat(captor.getValue().rol()).isEqualTo(Rol.SOLICITANTE);
    }

    @Test
    void rechazaCorreoDuplicadoYNoGuarda() {
        when(usuarioRepository.existePorCorreoElectronico("ana@correo.com")).thenReturn(true);

        assertThrows(CorreoDuplicadoException.class,
                () -> service.registrar(command("Ana Maria", "ana@correo.com")));

        verify(usuarioRepository, never()).guardar(any(Usuario.class));
    }

    @Test
    void rechazaDatosInvalidosAntesDeConsultarElRepositorio() {
        RegistrarUsuarioCommand invalido = new RegistrarUsuarioCommand(
                "", "Perez", null, null, null, "correo-invalido", new BigDecimal("20000000"));

        assertThrows(DatoInvalidoException.class, () -> service.registrar(invalido));

        verifyNoInteractions(usuarioRepository);
    }
}
