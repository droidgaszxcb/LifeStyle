package com.team.lifestyle.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class SwaggerConfig {
	
    @Bean
    OpenAPI openAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Lifestyle Shopping Mall API")
                        .description("남성용 AI 라이프스타일 쇼핑몰 API 명세서")
                        .version("1.0.0"));
    }
}
