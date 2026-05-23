package com.wu.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI personalLedgerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Personal Ledger API")
                        .description("A simple personal income and expense management API built with Spring Boot, MyBatis Plus and MySQL.")
                        .version("v1.0.0")
                        .contact(new Contact().name("Demo Project")));
    }
}
