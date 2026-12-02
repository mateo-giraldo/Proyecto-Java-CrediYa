package com.crediya.auth.application.service;

import com.crediya.auth.application.command.IniciarSesionCommand;
import com.crediya.auth.application.dto.SesionIniciadaResponse;
import com.crediya.auth.domain.exception.CredencialesInvalidasException;
import com.crediya.auth.domain.exception.DatoInvalidoException;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.port.in.IniciarSesionUseCase;
import com.crediya.auth.domain.port.out.JwtTokenPort;
import com.crediya.auth.domain.port.out.PasswordEncoderPort;
import com.crediya.auth.domain.port.out.UsuarioRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/**
 * Implementacion del caso de uso de inicio de sesion.
 *
 * <p>Reglas de la historia:</p>
 * <ul>
 *   <li>El acceso es con correo y clave.</li>
 *   <li>Se valida que el usuario exista y que la clave coincida con el hash.</li>
 *   <li>El numero de intentos es ilimitado: no se bloquea la cuenta.</li>
 *   <li>El mensaje de error es siempre el mismo para no revelar si el correo
 *       existe (evita enumeracion de usuarios).</li>
 *   <li>Nunca se registra la clave en los logs.</li>
 * </ul>
 */
@Service
public class IniciarSesionService implements IniciarSesionUseCase {

    private static final Logger log = LoggerFactory.getLogger(IniciarSesionService.class);

    /**
     * Hash de relleno usado cuando el correo no existe. Compararlo permite que
     * el tiempo de respuesta sea similar al de un correo existente con clave
     * incorrecta, dificultando ataques de temporizacion.
     */
    private static final String HASH_RELLENO =
            "$2a$12$LEK2qicKonhgP3fB3.M0SeIZx0Yd3zMIvPJhm2IQ60nuMZmeFrf2m";

    private final UsuarioRepositoryPort usuarioRepository;
    private final PasswordEncoderPort passwordEncoderPort;
    private final JwtTokenPort jwtTokenPort;

    public IniciarSesionService(UsuarioRepositoryPort usuarioRepository,
                                PasswordEncoderPort passwordEncoderPort,
                                JwtTokenPort jwtTokenPort) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoderPort = passwordEncoderPort;
        this.jwtTokenPort = jwtTokenPort;
    }

    @Override
    @Transactional(readOnly = true)
    public SesionIniciadaResponse iniciarSesion(IniciarSesionCommand command) {
        if (command == null
                || command.correoElectronico() == null || command.correoElectronico().isBlank()
                || command.clave() == null || command.clave().isBlank()) {
            throw new DatoInvalidoException("El correo electronico y la clave son obligatorios");
        }

        String correoNormalizado = command.correoElectronico().trim().toLowerCase();
        log.info("Intento de inicio de sesion correo={}", enmascararCorreo(correoNormalizado));

        Optional<Usuario> usuarioEncontrado =
                usuarioRepository.buscarPorCorreoElectronico(correoNormalizado);

        if (usuarioEncontrado.isEmpty()) {
            // Comparacion de relleno: no revela si el correo existe.
            passwordEncoderPort.coincide(command.clave(), HASH_RELLENO);
            log.warn("Inicio de sesion fallido: el correo no esta registrado");
            throw new CredencialesInvalidasException();
        }

        Usuario usuario = usuarioEncontrado.get();
        boolean claveCorrecta = passwordEncoderPort.coincide(command.clave(), usuario.claveHash());
        if (!claveCorrecta) {
            log.warn("Inicio de sesion fallido: clave incorrecta para usuarioId={}", usuario.id());
            throw new CredencialesInvalidasException();
        }

        String token = jwtTokenPort.generarToken(usuario);
        long expiracionSegundos = jwtTokenPort.expiracionEnSegundos();
        Instant expiraEn = Instant.now().plusSeconds(expiracionSegundos);

        log.info("Inicio de sesion exitoso usuarioId={} rol={} correo={}",
                usuario.id(), usuario.rol(), enmascararCorreo(usuario.correoElectronico()));

        return SesionIniciadaResponse.desde(usuario, token, expiracionSegundos, expiraEn);
    }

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
