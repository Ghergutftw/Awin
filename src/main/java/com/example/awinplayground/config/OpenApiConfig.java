package com.example.awinplayground.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI merchantDashboardOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Awin Merchant Dashboard API")
                .description("Backend API powering the Awin merchant dashboard: KPI summary, "
                        + "revenue trend and to-do list per merchant.")
                .version("v1"));
    }
}
