package com.cmq.config;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * RocketMQ配置类
 */
@Configuration
public class RocketMQConfig {
    
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
    
    // RocketMQTemplate bean会由rocketmq-spring-boot-starter自动配置
    // 我们不需要手动创建，只需要确保依赖正确引入即可
}