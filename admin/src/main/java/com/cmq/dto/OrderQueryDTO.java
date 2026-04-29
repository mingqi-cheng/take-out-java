package com.cmq.dto;

import lombok.Data;

/**
 * 订单查询DTO
 * 
 * @author cmq
 */
@Data
public class OrderQueryDTO {
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 订单状态
     */
    private Integer status;
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 页码
     */
    private Integer pageNum = 1;
    
    /**
     * 每页大小
     */
    private Integer pageSize = 10;
}
