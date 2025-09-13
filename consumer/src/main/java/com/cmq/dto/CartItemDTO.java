package com.cmq.dto;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车项DTO
 */
@Data
public class CartItemDTO {
    /**
     * 菜品ID
     */
    private Long dishId;
    
    /**
     * 数量
     */
    private Integer quantity;
    /**
     * 饭店id
     */
    private Long merchant_id;
    
    /**
     * 商家名称
     */
    private String merchantName;
    
    /**
     * 菜品名称
     */
    private String dishName;
    
    /**
     * 菜品图片URL
     */
    private String dishImage;
    
    /**
     * 单价
     */
    private BigDecimal price;
    
    /**
     * 小计金额
     */
    private BigDecimal subtotal;
}