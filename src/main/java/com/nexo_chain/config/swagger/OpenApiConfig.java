package com.nexo_chain.config.swagger;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("NexoChain API")
                        .version("1.0.0")
                        .description("REST API for multi-company traceability of lots, boxes, pallets, "
                                + "shipments, receipts, transformations, inventory, and incidents.")
                )
                .addSecurityItem(new SecurityRequirement().addList("JavaBearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("JavaBearerAuth",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("JWT token obtained from POST /auth/login")
                        )
                );
    }

    @Bean
    public OpenApiCustomizer globalErrorResponsesCustomizer() {
        return openApi -> openApi.getPaths().values().forEach(pathItem ->
                pathItem.readOperations().forEach(operation -> {
                    if (operation.getResponses() == null) {
                        operation.setResponses(new ApiResponses());
                    }

                    operation.getResponses().putIfAbsent("400",
                            new ApiResponse().description("Invalid request or incorrect input data"));
                    operation.getResponses().putIfAbsent("401",
                            new ApiResponse().description("Missing, invalid, or expired token"));
                    operation.getResponses().putIfAbsent("403",
                            new ApiResponse().description("The user does not have permission for this resource"));
                    operation.getResponses().putIfAbsent("404",
                            new ApiResponse().description("Resource not found"));
                    operation.getResponses().putIfAbsent("409",
                            new ApiResponse().description("Business conflict or data integrity violation"));
                    operation.getResponses().putIfAbsent("429",
                            new ApiResponse().description("Too many requests or login attempts"));
                    operation.getResponses().putIfAbsent("500",
                            new ApiResponse().description("Internal server error"));
                })
        );
    }
}
