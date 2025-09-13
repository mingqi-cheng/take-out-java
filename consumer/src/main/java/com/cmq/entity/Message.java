package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 消息实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
@TableName("messages")
public class Message implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 发送者ID
     */
    @TableField("sender_id")
    private Long senderId;
    
    /**
     * 接收者ID
     */
    @TableField("receiver_id")
    private Long receiverId;
    
    /**
     * 订单ID（关联订单）
     */
    @TableField("order_id")
    private Long orderId;
    
    /**
     * 消息内容
     */
    @TableField("content")
    private String content;
    
    /**
     * 消息类型（1: 文本消息, 2: 图片消息, 3: 文件消息）
     */
    @TableField("type")
    private Integer type;
    
    /**
     * 是否已读（0: 未读, 1: 已读）
     */
    @TableField("is_read")
    private Integer isRead;
    
    /**
     * 创建时间
     */
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}