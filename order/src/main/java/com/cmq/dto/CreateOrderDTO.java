package com.cmq.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class CreateOrderDTO {

    private String  id;
    @NotNull(message = "用户ID不能为空")
    private Long userId;
    
    @NotNull(message = "地址ID不能为空")
    private Long addressId;
    
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;
    
    @NotEmpty(message = "订单项不能为空")
    @Valid
    private List<OrderItemDTO> items;
    
    @NotNull(message = "订单总金额不能为空")
    private BigDecimal totalAmount;
    
    @NotNull(message = "配送费不能为空")
    private BigDecimal deliveryFee;
    
    @NotNull(message = "包装费不能为空")
    private BigDecimal packagingFee;
    
    private String remark; // 备注
    
    /**
     * 订单项DTO
     */
    @Data
    public static class OrderItemDTO {
        
        @NotNull(message = "菜品ID不能为空")
        private Long dishId;
        
        @NotNull(message = "菜品名称不能为空")
        private String name;
        
        @NotNull(message = "菜品价格不能为空")
        private BigDecimal price;
        
        @NotNull(message = "数量不能为空")
        private Integer quantity;
    }
}