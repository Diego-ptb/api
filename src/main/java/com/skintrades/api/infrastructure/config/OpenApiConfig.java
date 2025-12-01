package com.skintrades.api.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

        @Value("${app.server-url:http://localhost:8080}")
        private String serverUrl;

        @Bean
        public OpenAPI customOpenAPI() {
                final String securitySchemeName = "bearerAuth";
                return new OpenAPI()
                                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                                .components(new Components()
                                                .addSecuritySchemes(securitySchemeName,
                                                                new SecurityScheme()
                                                                                .type(SecurityScheme.Type.HTTP)
                                                                                .scheme("bearer")
                                                                                .bearerFormat("JWT")))
                                .servers(List.of(new Server().url(serverUrl).description("API Server")))
                                .info(new Info()
                                                .title("SkinTrades API")
                                                .version("v2.0")
                                                .description("API for SkinTrades marketplace and trading platform. \n\n"
                                                                +
                                                                "Features:\n" +
                                                                "- **Catalog**: Browse global items.\n" +
                                                                "- **Inventory**: Manage user items.\n" +
                                                                "- **Marketplace**: Buy and sell items.\n" +
                                                                "- **Trades**: P2P trading system.\n\n" +
                                                                "Authentication:\n" +
                                                                "Most endpoints require a valid JWT token. Use the `Authorize` button to enter your token."));
        }
}
