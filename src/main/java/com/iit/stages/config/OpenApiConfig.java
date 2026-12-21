package com.iit.stages.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration OpenAPI 3 / Swagger UI avec schéma d'authentification Bearer JWT.
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI gestionStagesOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("API Gestion des Stages et du Suivi des Étudiants — IIT")
                        .description("API REST sécurisée par JWT (JSON / XML) du mini-projet Spring Boot (Groupe 1)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Groupe 1 — IIT")
                                .email("yassin.abida00@gmail.com")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Saisir le jeton JWT obtenu via POST /api/v1/auth/login")));
    }
}
