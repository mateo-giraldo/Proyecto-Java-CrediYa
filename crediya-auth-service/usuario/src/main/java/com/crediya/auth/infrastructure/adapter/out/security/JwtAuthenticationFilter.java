package com.crediya.auth.infrastructure.adapter.out.security;

import com.crediya.auth.domain.exception.TokenInvalidoException;
import com.crediya.auth.domain.model.UsuarioAutenticado;
import com.crediya.auth.domain.port.out.JwtTokenPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Filtro que lee el token JWT del encabezado {@code Authorization: Bearer ...},
 * lo valida y registra la autenticacion en el contexto de Spring Security.
 *
 * <p>Si el token no es valido no se autentica la peticion: la cadena de
 * seguridad devolvera 401 para los recursos protegidos. El mensaje se guarda
 * como atributo para que el {@code AuthenticationEntryPoint} lo use.</p>
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String ATRIBUTO_ERROR_TOKEN = "crediya.jwt.error";

    private static final Logger log = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    private static final String PREFIJO_BEARER = "Bearer ";

    private final JwtTokenPort jwtTokenPort;

    public JwtAuthenticationFilter(JwtTokenPort jwtTokenPort) {
        this.jwtTokenPort = jwtTokenPort;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String encabezado = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (encabezado != null && encabezado.startsWith(PREFIJO_BEARER)) {
            String token = encabezado.substring(PREFIJO_BEARER.length()).trim();
            try {
                UsuarioAutenticado usuario = jwtTokenPort.validarToken(token);
                List<SimpleGrantedAuthority> autoridades = List.of(
                        new SimpleGrantedAuthority("ROLE_" + usuario.rol().name()));

                UsernamePasswordAuthenticationToken autenticacion =
                        new UsernamePasswordAuthenticationToken(usuario, null, autoridades);
                autenticacion.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(autenticacion);
                log.debug("Token valido usuarioId={} rol={}",
                        usuario.id(), usuario.rol());
            } catch (TokenInvalidoException ex) {
                SecurityContextHolder.clearContext();
                request.setAttribute(ATRIBUTO_ERROR_TOKEN, ex.getMessage());
                log.warn("Token rechazado en {}: {}", request.getRequestURI(), ex.getMessage());
            }
        }

        filterChain.doFilter(request, response);
    }
}
