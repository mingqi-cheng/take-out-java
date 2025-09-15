package com.cmq.service;

import com.cmq.entity.ChatMessage;
import com.cmq.mq.ChatMessageProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 聊天服务
 * 整合WebSocket、Redis和RocketMQ实现分布式IM服务
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {
    
    private final ChatMessageProducer chatMessageProducer;
    private final RedisMessageService redisMessageService;
    private final MessageService messageService;
    
    /**
     * 发送聊天消息
     * @param chatMessage 聊天消息
     */
    public void sendChatMessage(ChatMessage chatMessage) {
        try {
            log.info("处理聊天消息发送请求: 发送者ID={}, 接收者ID={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId());
            
            // 1. 保存消息到数据库
            messageService.saveChatMessage(chatMessage);
            
            // 2. 发布消息到Redis（用于同一服务内的消息转发）
            redisMessageService.publishChatMessage(chatMessage);
            
            // 3. 发送消息到RocketMQ（用于跨服务的消息转发）
            chatMessageProducer.sendChatMessage(chatMessage);
            
            log.info("聊天消息处理完成: 发送者ID={}, 接收者ID={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("处理聊天消息发送请求失败: {}", e.getMessage(), e);
            throw new RuntimeException("消息发送失败", e);
        }
    }
    
    /**
     * 发送系统通知消息
     * @param chatMessage 系统通知消息
     */
    public void sendNotificationMessage(ChatMessage chatMessage) {
        try {
            log.info("处理系统通知消息发送请求: 接收者ID={}", chatMessage.getReceiverId());
            
            // 1. 保存消息到数据库
            messageService.saveChatMessage(chatMessage);
            
            // 2. 发布消息到Redis（用于同一服务内的消息转发）
            redisMessageService.publishNotificationMessage(chatMessage);
            
            // 3. 发送消息到RocketMQ（用于跨服务的消息转发）
            chatMessageProducer.sendNotificationMessage(chatMessage);
            
            log.info("系统通知消息处理完成: 接收者ID={}", chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("处理系统通知消息发送请求失败: {}", e.getMessage(), e);
            throw new RuntimeException("消息发送失败", e);
        }
    }
}