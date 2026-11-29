
package com.veranum.coreusuario.config;

import com.veranum.coreusuario.dto.ApiResponse;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;

import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;

import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class SecurityConfig {

    // Protección de contraseñas mediante BCrypt
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Convertir el rol del JWT en una autoridad
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("rol");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    // Manejar errores de autenticación
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint(
            JsonMapper jsonMapper) {

        BearerTokenAuthenticationEntryPoint delegado =
                new BearerTokenAuthenticationEntryPoint();

        return (request, response, exception) -> {

            delegado.commence(request, response, exception);

            int codigo = response.getStatus();

            String mensaje = codigo == 401
                    ? "Token ausente, invalido o expirado"
                    : "Solicitud de autenticacion invalida";

            escribirRespuesta(
                    response,
                    jsonMapper,
                    codigo,
                    mensaje
            );
        };
    }

    // Manejar errores de autorización 403
    @Bean
    public AccessDeniedHandler accessDeniedHandler(
            JsonMapper jsonMapper) {

        BearerTokenAccessDeniedHandler delegado =
                new BearerTokenAccessDeniedHandler();

        return (request, response, exception) -> {

            delegado.handle(request, response, exception);

            escribirRespuesta(
                    response,
                    jsonMapper,
                    403,
                    "No tienes permisos para realizar esta operacion"
            );
        };
    }

    // Generar respuesta JSON utilizando ApiResponse
    private void escribirRespuesta(
            HttpServletResponse response,
            JsonMapper jsonMapper,
            int codigo,
            String mensaje) throws IOException {

        response.setStatus(codigo);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(
                StandardCharsets.UTF_8.name()
        );

        ApiResponse<Object> respuesta =
                new ApiResponse<>(
                        codigo,
                        mensaje,
                        true,
                        null
                );

        jsonMapper.writeValue(
                response.getOutputStream(),
                respuesta
        );
    }

    // Configuración de seguridad y permisos
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationEntryPoint authenticationEntryPoint,
            AccessDeniedHandler accessDeniedHandler)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Login público
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/login"
                        ).permitAll()

                        // Documentación Swagger
                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // Validación de usuarios para reservas
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/usuarios/validar-reserva/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPCIONISTA",
                                "CLIENTE"
                        )

                        // Consulta de roles
                        .requestMatchers(
                                "/api/v1/roles/**",
                                "/api/v1/usuarios/roles"
                        ).hasRole("ADMIN")

                        // Listar usuarios y consultar por ID
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/usuarios",
                                "/api/v1/usuarios/{id}"
                        ).hasAnyRole(
                                "ADMIN",
                                "RECEPCIONISTA"
                        )

                        // Crear usuarios
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/usuarios"
                        ).hasRole("ADMIN")

                        // Actualizar, bloquear y desbloquear
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/usuarios/**"
                        ).hasRole("ADMIN")

                        // Eliminar usuarios
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/usuarios/**"
                        ).hasRole("ADMIN")

                        // Otras operaciones de usuarios
                        .requestMatchers(
                                "/api/v1/usuarios/**"
                        ).hasRole("ADMIN")

                        // Denegar rutas no autorizadas
                        .anyRequest().denyAll()
                )

                // Respuestas personalizadas de seguridad
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )
                        .accessDeniedHandler(
                                accessDeniedHandler
                        )
                )

                // Validación del JWT
                .oauth2ResourceServer(oauth2 -> oauth2

                        .authenticationEntryPoint(
                                authenticationEntryPoint
                        )

                        .accessDeniedHandler(
                                accessDeniedHandler
                        )

                        .jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter()
                                )
                        )
                );

        return http.build();
    }
}
