package com.cmq.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 聊天消息实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-15
 */
@Data
public class ChatMessage {
    /**
     * 消息类型枚举
     */
    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE
    }
    
    /**
     * 消息类型
     */
    private MessageType type;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 发送者名称
     */
    private String senderName;
    
    /**
     * 发送者类型（1: 用户, 2: 商家）
     */
    private Integer senderType;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
    /**
     * 接收者名称
     */
    private String receiverName;
    
    /**
     * 接收者类型（1: 用户, 2: 商家）
     */
    private Integer receiverType;
    
    /**
     * 订单ID
     */
    private Long orderId;
    
    /**
     * 消息内容
     */
    private String content;
    
    /**
     * 消息类型（1: 文本消息, 2: 图片消息, 3: 文件消息）
     */
    private Integer contentType = 1;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime = LocalDateTime.now();
}