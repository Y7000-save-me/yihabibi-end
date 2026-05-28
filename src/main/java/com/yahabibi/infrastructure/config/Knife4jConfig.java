package com.yahabibi.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI yahabibiOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("YaHabibi Backend API")
                .description("API documentation for the YaHabibi backend service.")
                .version("v1.0.0"));
    }
}
