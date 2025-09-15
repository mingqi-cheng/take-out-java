package com.cmq.config;

import com.cmq.listener.RedisMessageListener;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter;

/**
 * Redis消息监听器配置类（商家服务）
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Configuration
@RequiredArgsConstructor
public class RedisMessageListenerConfig {
    
    private final RedisMessageListener redisMessageListener;
    
    /**
     * 配置Redis消息监听容器
     * @param connectionFactory Redis连接工厂
     * @return Redis消息监听容器
     */
    public RedisMessageListenerContainer redisMessageListenerContainer(
            RedisConnectionFactory connectionFactory) {
        RedisMessageListenerContainer container = new RedisMessageListenerContainer();
        container.setConnectionFactory(connectionFactory);
        
        // 注册消息监听器
        container.addMessageListener(
                new MessageListenerAdapter(redisMessageListener), 
                new PatternTopic("chat-message-channel"));
        
        container.addMessageListener(
                new MessageListenerAdapter(redisMessageListener), 
                new PatternTopic("notification-message-channel"));
        
        return container;
    }
}