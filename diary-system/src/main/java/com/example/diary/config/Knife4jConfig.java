package com.example.diary.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;

/**
 * Knife4j/Swagger接口文档配置类
 *
 * @author diary-system
 * @since 1.0.0
 */
@Configuration
public class Knife4jConfig {

    /**
     * 配置OpenAPI信息
     *
     * @return OpenAPI
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("家庭学习工作台 API 文档")
                        .version("1.5.0")
                        .description("家庭学习工作台接口文档：学习日志 / 学习任务 / 统计 / 教资备考 / 大屏看板（Spring Boot 3 + MyBatis-Plus + Redis）")
                        .contact(new Contact()
                                .name("diary-system")
                                .url("https://example.com")
                                .email("diary@example.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                // 添加安全认证方案（Bearer Token）
                .schemaRequirement(HttpHeaders.AUTHORIZATION, securityScheme())
                // 全局添加安全要求
                .addSecurityItem(new SecurityRequirement().addList(HttpHeaders.AUTHORIZATION));
    }

    /**
     * 配置安全方案
     *
     * @return SecurityScheme
     */
    private SecurityScheme securityScheme() {
        return new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .in(SecurityScheme.In.HEADER)
                .name(HttpHeaders.AUTHORIZATION);
    }
}
