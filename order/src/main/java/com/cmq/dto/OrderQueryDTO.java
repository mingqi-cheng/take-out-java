package com.cmq.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 订单查询DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class OrderQueryDTO extends com.cmq.dto.PageQuery {
    
    private Long userId; // 用户ID
    
    private Long merchantId; // 商家ID
    
    private Integer status; // 订单状态
    
    private Integer paymentStatus; // 支付状态
    
    private String orderNo; // 订单号
    
    private LocalDateTime startTime; // 开始时间
    
    private LocalDateTime endTime; // 结束时间
}