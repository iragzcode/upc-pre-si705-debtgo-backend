package com.empresa.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI 3 / Swagger UI con soporte global de Bearer Authentication (JWT).
 */
@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "Bearer Authentication";

    @Bean
    public OpenAPI debtGoOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("DebtGo API REST v1")
                        .version("1.0.0")
                        .description("API REST bajo Arquitectura Limpia / DDD para gestión inteligente de deudas, pagos, presupuestos, gastos, alertas y educación financiera (SI705).")
                        .contact(new Contact().name("Equipo DebtGo - SI705")))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Ingrese el token JWT obtenido en POST /api/v1/auth/sign-in")));
    }
}
