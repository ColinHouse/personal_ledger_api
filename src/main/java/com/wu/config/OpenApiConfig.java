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
                        .description("Spring Boot、MyBatis Plus、MySQLで作成した個人向け収支管理APIです。\n\n"
                                + "中文：基于 Spring Boot、MyBatis Plus 和 MySQL 实现的个人记账 API。")
                        .version("v1.0.0")
                        .contact(new Contact().name("デモプロジェクト / Demo Project")));
    }
}
