package com.project.cms.config.audit.openapi;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.*;
import io.swagger.v3.oas.models.security.*;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cmsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Complaint Management System API")
                        .description("REST API for Complaint Management and Grievance Redressal")
                        .version("v0.1.0")
                        .contact(new Contact().name("CMS Team"))
                        .license(new License().name("Proprietary")))
                .externalDocs(new ExternalDocumentation()
                        .description("Swagger UI")
                        .url("/swagger-ui/index.html"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth",
                                new SecurityScheme().type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer").bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }

    @Bean
    public GroupedOpenApi cmsGroupedOpenApi() {
        return GroupedOpenApi.builder()
                .group("cms")
                .pathsToMatch("/api/**")
                .build();
    }
}
