package com.cmq.vo;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息VO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class MessageVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 发送者ID
     */
    private Long senderId;
    
    /**
     * 发送者名称
     */
    private String senderName;
    
    /**
     * 接收者ID
     */
    private Long receiverId;
    
    /**
     * 接收者名称
     */
    private String receiverName;
    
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
    private Integer type;
    
    /**
     * 是否已读（0: 未读, 1: 已读）
     */
    private Integer isRead;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}