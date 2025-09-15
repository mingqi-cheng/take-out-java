package com.cmq.controller;

import com.cmq.entity.ChatMessage;
import com.cmq.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

/**
 * WebSocket消息控制器（商家服务）
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class WebSocketController {
    
    private final ChatService chatService;
    
    /**
     * 处理聊天消息
     * @param chatMessage 聊天消息
     */
    @MessageMapping("/chat")
    public void handleChatMessage(@Payload ChatMessage chatMessage) {
        try {
            log.info("商家收到聊天消息: 发送者ID={}, 接收者ID={}, 内容={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId(), chatMessage.getContent());
            
            // 通过聊天服务处理消息发送
            chatService.sendChatMessage(chatMessage);
            
            log.info("商家消息处理完成: 发送者ID={}, 接收者ID={}", 
                    chatMessage.getSenderId(), chatMessage.getReceiverId());
        } catch (Exception e) {
            log.error("商家处理聊天消息失败: {}", e.getMessage(), e);
        }
    }
}