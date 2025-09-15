package com.cmq.mq;

import com.cmq.entity.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

/**
 * 聊天消息消费者（商家服务）
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Component
@RocketMQMessageListener(topic = "chat-message-topic", consumerGroup = "merchant-chat-consumer-group")
@RequiredArgsConstructor
public class ChatMessageConsumer implements RocketMQListener<ChatMessage> {
    
    private final SimpMessagingTemplate messagingTemplate;
    
    /**
     * 处理接收到的聊天消息
     * @param chatMessage 聊天消息
     */
    @Override
    public void onMessage(ChatMessage chatMessage) {
        try {
            log.info("商家服务接收到聊天消息: 发送者ID={}, 接收者ID={}, 内容={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId(), chatMessage.getContent());
            
            // 将消息通过WebSocket发送给接收者
            messagingTemplate.convertAndSendToUser(
                    String.valueOf(chatMessage.getReceiverId()), 
                    "/queue/messages", 
                    chatMessage);
            
            log.info("聊天消息已转发给接收者: 接收者ID={}", chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("商家服务处理聊天消息失败: {}", e.getMessage(), e);
        }
    }
}