package com.cmq.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Consumer 服务配置类
 * 用于解决 Spring Boot 3.x 与 MyBatis-Plus 的兼容性问题
 *
 * @author cmq
 * @CreateTime: 2025-09-06
 */
@Configuration
public class ConsumerConfig {

    /**
     * 解决 factoryBeanObjectType 类型错误
     * 通过显式定义 Bean 避免自动配置冲突
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean
    public String applicationName() {
        return "consumer-service";
    }
}