package com.wu.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI personalLedgerOpenAPI() {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .info(new Info()
                        .title("Personal Ledger API")
                        .description("Spring Boot、MyBatis Plus、MySQLで作成した個人向け収支管理APIです。\n\n"
                                + "ログイン後、data.token の値だけを Authorize に貼り付けてください。\n\n"
                                + "中文：登录后将 data.token 的值粘贴到 Authorize，不用加 Bearer 前缀。")
                        .version("v1.0.0")
                        .contact(new Contact().name("デモプロジェクト / Demo Project")));
    }
}
