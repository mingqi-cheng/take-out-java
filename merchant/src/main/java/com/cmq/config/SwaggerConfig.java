package com.cmq.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger配置类
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("商家服务API")
                        .version("1.0")
                        .description("外卖系统商家服务接口文档")
                        .contact(new Contact()
                                .name("技术支持")
                                .email("support@takeaway.com")));
    }
}