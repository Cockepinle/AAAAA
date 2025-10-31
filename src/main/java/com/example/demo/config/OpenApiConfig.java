package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI clothingStoreAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Clothing Store API")
                        .description("REST API для интернет-магазина одежды. " +
                                "Поддерживаются CRUD-операции для категорий, товаров, клиентов и заказов.")
                        .version("1.0")
                );
    }
}
