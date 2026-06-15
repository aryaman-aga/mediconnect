package com.mediconnect.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI mediConnectOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MediConnect API")
                        .version("1.0.0")
                        .description("REST API for doctor discovery, patient and doctor profiles, "
                                + "appointment management, authentication, and notifications.")
                        .contact(new Contact().name("MediConnect")))
                .components(new Components().addSecuritySchemes(
                        BEARER_AUTH,
                        new SecurityScheme()
                                .name(BEARER_AUTH)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT returned by the login or registration endpoint")
                ));
    }
}
