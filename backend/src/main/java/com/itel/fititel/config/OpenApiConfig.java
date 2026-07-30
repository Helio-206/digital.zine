package com.itel.fititel.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI metadata. Exposes a bearer-JWT security scheme so the
 * Swagger UI "Authorize" button lets a caller paste a login token and try the
 * protected endpoints.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    OpenAPI fititelOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("FITITEL Digital Magazine API")
                        .version("v1")
                        .description("Backend da Revista Digital FITITEL. "
                                + "Autenticação por JWT (Bearer); use POST /api/v1/auth/login para obter um token."))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
