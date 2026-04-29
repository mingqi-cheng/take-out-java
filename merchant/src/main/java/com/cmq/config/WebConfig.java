package com.cmq.config;

import com.cmq.interceptor.JwtInterceptor;
import com.cmq.interceptor.UserContextInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 *
 * @author cmq
 * @CreateTime: 2025-01-06
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    
    private final JwtInterceptor jwtInterceptor;
    private final UserContextInterceptor userContextInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 添加用户上下文拦截器（优先级最高）
        registry.addInterceptor(userContextInterceptor)
                .addPathPatterns("/api/**")
                .order(1);
        
        // TODO: 临时关闭JWT token验证（开发/测试环境）
        // 生产环境请取消注释，启用token验证
        /*
        // 添加JWT拦截器（优先级较高）
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**") // 拦截所有API请求
                .excludePathPatterns(
                    "/api/users/register",     // 用户注册
                    "/api/users/login",        // 用户登录
                    "/api/users/check/**",     // 用户信息检查
                    "/api/token/refresh",      // Token刷新
                    "/api/merchants/active",   // 获取营业中的商家
                    "/api/merchants",          // 获取商家列表
                    "/api/dishes",             // 获取菜品列表
                    "/api/categories/**",      // 获取分类列表
                    "/actuator/**",            // 监控端点
                    "/swagger-ui/**",          // Swagger UI
                    "/v3/api-docs/**" ,        // API文档
                    "/api/merchant-register"   // 注册
                )
                .order(2);
        */
    }
}