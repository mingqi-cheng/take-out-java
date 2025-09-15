package com.cmq.service;

import com.cmq.entity.ChatMessage;
import com.cmq.mq.ChatMessageProducer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.mockito.Mockito.*;

/**
 * 聊天服务测试类
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
class ChatServiceTest {
    
    @Mock
    private ChatMessageProducer chatMessageProducer;
    
    @Mock
    private RedisMessageService redisMessageService;
    
    @Mock
    private MessageService messageService;
    
    @InjectMocks
    private ChatService chatService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testSendChatMessage() {
        // 准备测试数据
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setSenderId(1L);
        chatMessage.setReceiverId(2L);
        chatMessage.setContent("Hello, World!");
        chatMessage.setContentType(1);
        
        // 执行测试
        chatService.sendChatMessage(chatMessage);
        
        // 验证结果
        verify(messageService, times(1)).saveChatMessage(chatMessage);
        verify(redisMessageService, times(1)).publishChatMessage(chatMessage);
        verify(chatMessageProducer, times(1)).sendChatMessage(chatMessage);
    }
    
    @Test
    void testSendNotificationMessage() {
        // 准备测试数据
        ChatMessage chatMessage = new ChatMessage();
        chatMessage.setReceiverId(1L);
        chatMessage.setContent("System notification");
        chatMessage.setContentType(1);
        chatMessage.setType(ChatMessage.MessageType.CHAT);
        
        // 执行测试
        chatService.sendNotificationMessage(chatMessage);
        
        // 验证结果
        verify(messageService, times(1)).saveChatMessage(chatMessage);
        verify(redisMessageService, times(1)).publishNotificationMessage(chatMessage);
        verify(chatMessageProducer, times(1)).sendNotificationMessage(chatMessage);
    }
}