package com.cmq.mq;

import com.cmq.entity.ChatMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

/**
 * 聊天消息生产者
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ChatMessageProducer {

    private final RocketMQTemplate rocketMQTemplate;
    
    /**
     * 发送聊天消息
     * @param chatMessage 聊天消息
     */
    public void sendChatMessage(ChatMessage chatMessage) {
        try {
            rocketMQTemplate.sendOneWay("chat-message-topic", 
                MessageBuilder.withPayload(chatMessage).build());
            log.info("发送聊天消息成功: 发送者ID={}, 接收者ID={}, 内容={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId(), chatMessage.getContent());
        } catch (Exception e) {
            log.error("发送聊天消息失败: {}", e.getMessage(), e);
        }
    }
    
    /**
     * 发送系统通知消息
     * @param chatMessage 系统通知消息
     */
    public void sendNotificationMessage(ChatMessage chatMessage) {
        try {
            rocketMQTemplate.sendOneWay("notification-message-topic", 
                MessageBuilder.withPayload(chatMessage).build());
            log.info("发送系统通知消息成功: 接收者ID={}, 内容={}", 
                    chatMessage.getReceiverId(), chatMessage.getContent());
        } catch (Exception e) {
            log.error("发送系统通知消息失败: {}", e.getMessage(), e);
        }
    }
}