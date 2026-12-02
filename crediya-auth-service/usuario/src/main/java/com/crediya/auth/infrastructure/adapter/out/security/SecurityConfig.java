package com.crediya.auth.infrastructure.adapter.out.security;

import com.crediya.auth.domain.port.out.JwtTokenPort;
import com.crediya.auth.infrastructure.config.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuracion de seguridad imperativa (servlet) basada en JWT.
 *
 * <p>No se usan sesiones HTTP ni formularios de login de Spring Security:
 * cada peticion se autentica con el token Bearer. El endpoint de login y los
 * recursos estaticos del frontend son publicos; el registro de usuarios exige
 * rol ADMINISTRADOR o ASESOR.</p>
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(excepciones -> excepciones
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                // Permite la consola H2 dentro de su propio frame.
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(auth -> auth
                        // Frontend sencillo servido por este mismo microservicio.
                        .requestMatchers("/", "/index.html", "/styles.css", "/app.js",
                                "/favicon.ico", "/assets/**").permitAll()
                        .requestMatchers("/error").permitAll()
                        // Login publico.
                        .requestMatchers(HttpMethod.POST, "/api/v1/login").permitAll()
                        // Documentacion.
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/**").permitAll()
                        // Consola local de base de datos.
                        .requestMatchers("/h2-console/**").permitAll()
                        // HU3: solo admin/asesor pueden registrar usuarios.
                        .requestMatchers(HttpMethod.POST, "/api/v1/usuarios")
                        .hasAnyRole("ADMINISTRADOR", "ASESOR")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenPort jwtTokenPort) {
        return new JwtAuthenticationFilter(jwtTokenPort);
    }

    /**
     * Evita que Spring Boot registre el filtro dos veces (una en la cadena de
     * seguridad y otra como filtro servlet global).
     */
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(
            JwtAuthenticationFilter jwtAuthenticationFilter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registro =
                new FilterRegistrationBean<>(jwtAuthenticationFilter);
        registro.setEnabled(false);
        return registro;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuracion = new CorsConfiguration();
        // En local el frontend puede abrirse desde 8080/8081. En produccion
        // debe restringirse a los dominios reales.
        configuracion.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*"
        ));
        configuracion.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuracion.setAllowedHeaders(List.of("*"));
        configuracion.setExposedHeaders(List.of("X-Trace-Id"));
        configuracion.setAllowCredentials(false);
        configuracion.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracion);
        return source;
    }

    /**
     * Evita que Spring Boot cree el usuario "user" por defecto y escriba una
     * clave aleatoria en los logs. La autenticacion real es por JWT.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> {
            throw new UsernameNotFoundException("La autenticacion por formulario no esta habilitada");
        };
    }
}
