package com.cmq.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * JWT配置类
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    
    /**
     * JWT密钥
     */
    private String secret = "mySecretKeyForTakeawayServiceSystemJwtTokenGenerationAndValidation2025";
    
    /**
     * Token过期时间（毫秒）
     * 默认30分钟
     */
    private Long expiration = 30 * 60 * 1000L;
    
    /**
     * Token前缀
     */
    private String tokenPrefix = "Bearer ";
    
    /**
     * Header名称
     */
    private String headerName = "Authorization";
    
    /**
     * 不需要认证的路径
     */
    private String[] excludePaths = {
        "/api/users/register",
        "/api/users/login",
        "/api/test/**",
        "/actuator/**",
        "/swagger-ui/**",
        "/v3/api-docs/**",
        "/api/merchant-register",
    };
}