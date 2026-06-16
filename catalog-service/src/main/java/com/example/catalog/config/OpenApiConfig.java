package com.example.catalog.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI catalogOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("Catalog Service API")
                .description("Product catalogue — GitHub Copilot Advanced Demo")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Platform Team")
                    .email("platform@example.com")));
    }
}
