package com.example.tender.api;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI tenderOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Tender System API")
                .version("1.0.0")
                .description("RESTful вебсервіс системи проведення тендерів. "
                        + "Помилки повертаються у форматі RFC 9457 (application/problem+json) з полями status, title, detail. "
                        + "Функції безпеки не реалізовані."));
    }
}
