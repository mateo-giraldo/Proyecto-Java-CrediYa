package com.crediya.auth.application.service;

import com.crediya.auth.application.command.RegistrarUsuarioCommand;
import com.crediya.auth.application.dto.UsuarioRegistradoResponse;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.port.in.RegistrarUsuarioUseCase;
import com.crediya.auth.domain.port.out.PasswordEncoderPort;
import com.crediya.auth.domain.port.out.UsuarioRepositoryPort;
import com.crediya.auth.domain.service.ValidacionUsuarioDomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementacion del caso de uso de registro de usuarios.
 *
 * <p>Orquesta: normalizar datos -> validar reglas de dominio -> cifrar la clave
 * -> verificar correo/documento duplicado -> guardar. La anotacion
 * {@code @Transactional} garantiza que la verificacion y el guardado formen una
 * sola operacion atomica: si el guardado falla, no queda nada a medias.</p>
 *
 * <p>El registro queda expuesto solo para usuarios con rol ADMINISTRADOR o
 * ASESOR; esa regla se aplica en la capa de seguridad y se refuerza con
 * {@code @PreAuthorize} en el controlador.</p>
 */
@Service
public class RegistrarUsuarioService implements RegistrarUsuarioUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegistrarUsuarioService.class);

    private final UsuarioRepositoryPort usuarioRepository;
    private final ValidacionUsuarioDomainService validacionUsuarioDomainService;
    private final PasswordEncoderPort passwordEncoderPort;

    public RegistrarUsuarioService(UsuarioRepositoryPort usuarioRepository,
                                   ValidacionUsuarioDomainService validacionUsuarioDomainService,
                                   PasswordEncoderPort passwordEncoderPort) {
        this.usuarioRepository = usuarioRepository;
        this.validacionUsuarioDomainService = validacionUsuarioDomainService;
        this.passwordEncoderPort = passwordEncoderPort;
    }

    @Override
    @Transactional
    public UsuarioRegistradoResponse registrar(RegistrarUsuarioCommand command) {
        if (command == null) {
            throw new DatoInvalidoException("Los datos del usuario son obligatorios");
        }

        String correoNormalizado = normalizarCorreo(command.correoElectronico());
        String documentoNormalizado = limpiar(command.documentoIdentidad());

        log.info("Iniciando registro de usuario con correo={}", enmascararCorreo(correoNormalizado));

        // La clave se valida y cifra antes de entrar al modelo de dominio.
        validacionUsuarioDomainService.validarClave(command.clave());
        String claveHash = passwordEncoderPort.encriptar(command.clave());

        Usuario usuario = new Usuario(
                null,
                limpiar(command.nombres()),
                limpiar(command.apellidos()),
                command.fechaNacimiento(),
                limpiar(command.direccion()),
                limpiar(command.telefono()),
                correoNormalizado,
                documentoNormalizado,
                command.salarioBase(),
                claveHash,
                Rol.SOLICITANTE
        );

        validacionUsuarioDomainService.validar(usuario);

        boolean correoYaExiste = usuarioRepository.existePorCorreoElectronico(correoNormalizado);
        validacionUsuarioDomainService.validarCorreoNoRegistrado(correoNormalizado, correoYaExiste);

        boolean documentoYaExiste = usuarioRepository.existePorDocumentoIdentidad(documentoNormalizado);
        validacionUsuarioDomainService.validarDocumentoNoRegistrado(documentoNormalizado, documentoYaExiste);

        Usuario usuarioGuardado = usuarioRepository.guardar(usuario);
        log.info("Usuario registrado correctamente con id={} rol={}",
                usuarioGuardado.id(), usuarioGuardado.rol());

        return UsuarioRegistradoResponse.desde(usuarioGuardado);
    }

    private String normalizarCorreo(String correo) {
        return correo == null ? null : correo.trim().toLowerCase();
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }

    /**
     * Evita escribir el correo completo en los logs (dato personal).
     */
    private String enmascararCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            return "sin-correo";
        }
        int posicionArroba = correo.indexOf('@');
        if (posicionArroba <= 1) {
            return "***";
        }
        return correo.charAt(0) + "***" + correo.substring(posicionArroba);
    }
}
