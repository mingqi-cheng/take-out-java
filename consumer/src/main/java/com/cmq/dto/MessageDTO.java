package com.cmq.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 消息DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class MessageDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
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
    private Integer type = 1;
}