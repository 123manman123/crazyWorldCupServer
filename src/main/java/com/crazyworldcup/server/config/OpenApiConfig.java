package com.crazyworldcup.server.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI crazyWorldCupOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("CrazyWorldCup 接口文档")
                        .description("疯狂世界杯项目接口文档，包含赛程、资讯、积分榜、竞猜、用户和排行榜等接口说明。")
                        .version("1.0.0")
                        .contact(new Contact().name("CrazyWorldCup")));
    }
}
