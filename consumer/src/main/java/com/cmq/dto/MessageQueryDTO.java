package com.cmq.dto;

import lombok.Data;
import java.io.Serializable;

/**
 * 消息查询DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class MessageQueryDTO implements Serializable {
    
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
     * 页码
     */
    private Integer page = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}