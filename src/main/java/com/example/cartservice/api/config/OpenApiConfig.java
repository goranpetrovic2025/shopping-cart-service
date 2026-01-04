package com.example.cartservice.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

// customize the OpenAPI metadata (title, version, description)
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cartServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Shopping Cart Service API")
                        .description("Microservice for managing customer shopping carts, items, and checkout processes.")
                        .version("v1.0.0"));
    }
}
