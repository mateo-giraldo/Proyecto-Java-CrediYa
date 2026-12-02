package com.crediya.auth.infrastructure.adapter.out.security;

import com.crediya.auth.domain.exception.TokenInvalidoException;
import com.crediya.auth.domain.model.Rol;
import com.crediya.auth.domain.model.Usuario;
import com.crediya.auth.domain.model.UsuarioAutenticado;
import com.crediya.auth.domain.port.out.JwtTokenPort;
import com.crediya.auth.infrastructure.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Adaptador de JWT basado en jjwt.
 *
 * <p>El token se firma con HMAC-SHA256 usando un secreto compartido con el
 * microservicio de solicitudes. El secreto debe ser el mismo en ambos servicios.</p>
 */
@Component
public class JwtTokenAdapter implements JwtTokenPort {

    private static final Logger log = LoggerFactory.getLogger(JwtTokenAdapter.class);
    private static final String EMISOR = "crediya-auth";
    private static final String CLAIM_USUARIO_ID = "uid";
    private static final String CLAIM_DOCUMENTO = "documento";
    private static final String CLAIM_ROL = "rol";
    private static final String CLAIM_NOMBRES = "nombres";

    private final SecretKey clave;
    private final long expiracionMinutos;

    public JwtTokenAdapter(JwtProperties properties) {
        this.clave = Keys.hmacShaKeyFor(properties.secret().getBytes(StandardCharsets.UTF_8));
        this.expiracionMinutos = properties.expirationMinutes();
    }

    @Override
    public String generarToken(Usuario usuario) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .issuer(EMISOR)
                .subject(usuario.correoElectronico())
                .claim(CLAIM_USUARIO_ID, String.valueOf(usuario.id()))
                .claim(CLAIM_DOCUMENTO, usuario.documentoIdentidad())
                .claim(CLAIM_ROL, usuario.rol().name())
                .claim(CLAIM_NOMBRES, usuario.nombres())
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plusSeconds(expiracionEnSegundos())))
                .signWith(clave)
                .compact();
    }

    @Override
    public UsuarioAutenticado validarToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(clave)
                    .requireIssuer(EMISOR)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String rolTexto = claims.get(CLAIM_ROL, String.class);
            if (rolTexto == null) {
                throw new IllegalArgumentException("El token no contiene el rol");
            }

            return new UsuarioAutenticado(
                    parsearId(claims.get(CLAIM_USUARIO_ID)),
                    claims.getSubject(),
                    claims.get(CLAIM_DOCUMENTO, String.class),
                    claims.get(CLAIM_NOMBRES, String.class),
                    Rol.valueOf(rolTexto)
            );
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("Token JWT invalido: {}", ex.getMessage());
            throw new TokenInvalidoException("El token de acceso no es valido o ha expirado");
        }
    }

    @Override
    public long expiracionEnSegundos() {
        return expiracionMinutos * 60;
    }

    private Long parsearId(Object valor) {
        if (valor == null) {
            return null;
        }
        return Long.valueOf(String.valueOf(valor));
    }
}
