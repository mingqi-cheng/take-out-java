package com.cmq.listener;

import com.cmq.entity.ChatMessage;
import com.cmq.service.MessageService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * Redis消息监听器
 * 用于监听其他服务发送的聊天消息
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisMessageListener implements MessageListener {
    
    private final SimpMessagingTemplate messagingTemplate;
    private final MessageService messageService;
    private final ObjectMapper objectMapper;
    
    /**
     * 处理接收到的Redis消息
     * @param message Redis消息
     * @param pattern 匹配模式
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // 将消息体转换为字符串
            String messageBody = new String(message.getBody());
            log.info("接收到Redis消息: {}", messageBody);
            
            // 将JSON字符串转换为ChatMessage对象
            ChatMessage chatMessage = objectMapper.readValue(messageBody, ChatMessage.class);
            
            // 保存消息到数据库
            messageService.saveChatMessage(chatMessage);
            
            // 通过WebSocket将消息发送给接收者
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(chatMessage.getReceiverId()), 
                    "/queue/messages", 
                    chatMessage);
            
            log.info("Redis消息处理完成: 发送者ID={}, 接收者ID={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("处理Redis消息失败: {}", e.getMessage(), e);
        }
    }
}