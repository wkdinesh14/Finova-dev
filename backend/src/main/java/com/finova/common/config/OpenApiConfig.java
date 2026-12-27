package com.finova.common.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI finovaOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Finova Accounting API")
                .version("0.1.0-SNAPSHOT")
                .description("Multi-tenant SME double-entry accounting API for Sri Lanka (VAT, SSCL, WHT, SVAT)"))
            .components(new Components()
                .addSecuritySchemes("bearerAuth", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP)
                    .scheme("bearer")
                    .bearerFormat("JWT"))
                .addSecuritySchemes("tenantHeader", new SecurityScheme()
                    .type(SecurityScheme.Type.APIKEY)
                    .in(SecurityScheme.In.HEADER)
                    .name("X-Tenant-Id")))
            .addSecurityItem(new SecurityRequirement().addList("bearerAuth").addList("tenantHeader"));
    }
}