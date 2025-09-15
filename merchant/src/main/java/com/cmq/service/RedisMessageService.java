package com.cmq.service;

import com.cmq.entity.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis消息服务（商家服务）
 * 用于在服务间发布消息
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisMessageService {
    
    private final RedisTemplate<String, Object> redisQueueTemplate;
    private final ObjectMapper objectMapper;
    
    /**
     * 发布聊天消息到Redis
     * @param chatMessage 聊天消息
     */
    public void publishChatMessage(ChatMessage chatMessage) {
        try {
            // 将ChatMessage对象转换为JSON字符串
            String messageJson = objectMapper.writeValueAsString(chatMessage);
            
            // 发布消息到Redis频道
            redisQueueTemplate.convertAndSend("chat-message-channel", messageJson);
            
            log.info("商家发布聊天消息到Redis成功: 发送者ID={}, 接收者ID={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("商家发布聊天消息到Redis失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 发布系统通知消息到Redis
     * @param chatMessage 系统通知消息
     */
    public void publishNotificationMessage(ChatMessage chatMessage) {
        try {
            // 将ChatMessage对象转换为JSON字符串
            String messageJson = objectMapper.writeValueAsString(chatMessage);
            
            // 发布消息到Redis频道
            redisQueueTemplate.convertAndSend("notification-message-channel", messageJson);
            
            log.info("商家发布系统通知消息到Redis成功: 接收者ID={}", chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("商家发布系统通知消息到Redis失败: {}", e.getMessage(), e);
        }
    }
}