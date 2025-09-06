package com.cmq.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 创建订单DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class CreateOrderDTO {
    
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;
    
    @NotEmpty(message = "订单项不能为空")
    @Valid
    private List<OrderItemDTO> items;
    
    @NotNull(message = "收货地址ID不能为空")
    private Long addressId;
    
    private String remark; // 备注
    
    /**
     * 订单项DTO
     */
    @Data
    public static class OrderItemDTO {
        
        @NotNull(message = "菜品ID不能为空")
        private Long dishId;
        
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}