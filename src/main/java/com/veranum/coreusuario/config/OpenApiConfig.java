
package com.veranum.coreusuario.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI configurarOpenAPI() {

        return new OpenAPI()

                .info(new Info()
                        .title("Veranum Core - Gestión de Usuarios")
                        .description(
                                "Microservicio de gestión de usuarios, "
                                + "autenticación JWT y autorización por roles"
                        )
                        .version("1.0.0")
                )

                .components(new Components()
                        .addSecuritySchemes(
                                "bearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description(
                                                "Ingrese el token JWT obtenido "
                                                + "mediante el inicio de sesión"
                                        )
                        )
                );
    }
}
