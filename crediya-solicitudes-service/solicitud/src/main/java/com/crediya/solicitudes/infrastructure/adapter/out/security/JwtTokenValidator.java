package com.crediya.solicitudes.infrastructure.adapter.out.security;

import com.crediya.solicitudes.domain.exception.TokenInvalidoException;
import com.crediya.solicitudes.domain.model.RolUsuario;
import com.crediya.solicitudes.domain.model.UsuarioAutenticado;
import com.crediya.solicitudes.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

/**
 * Valida los tokens JWT emitidos por el microservicio de autenticacion.
 *
 * <p>El microservicio de solicitudes no emite tokens: solo comprueba la firma,
 * el emisor y la vigencia, y extrae el rol y el documento del usuario.</p>
 */
@Component
public class JwtTokenValidator {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenValidator.class);
    private static final String EMISOR = "crediya-auth";
    private static final String CLAIM_USUARIO_ID = "uid";
    private static final String CLAIM_DOCUMENTO = "documento";
    private static final String CLAIM_ROL = "rol";

    private final SecretKey clave;

    public JwtTokenValidator(JwtProperties properties) {
        this.clave = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public UsuarioAutenticado validar(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(EMISOR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String rolTexto = claims.get(CLAIM_ROL, String.class);
            String documento = claims.get(CLAIM_DOCUMENTO, String.class);
            if (rolTexto == null || documento == null) {
                throw new IllegalArgumentException("El token no contiene rol o documento");
            }

            return new UsuarioAutenticado(
                    parsearId(claims.get(CLAIM_USUARIO_ID)),
                    claims.getSubject(),
                    documento,
                    RolUsuario.valueOf(rolTexto)
            );
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("Token JWT invalido: {}", ex.getMessage());
            throw new TokenInvalidoException("El token de acceso no es valido o ha expirado");
        }
    }

    private Long parsearId(Object valor) {
        if (valor == null) {
            return null;
        }
        return Long.valueOf(String.valueOf(valor));
    }
}
