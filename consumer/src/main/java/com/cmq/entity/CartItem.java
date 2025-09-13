package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购物车项实体类
 */
@Data
@TableName("cart_items")
public class CartItem {
    /**
     * 购物车项ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;
    
    /**
     * 商家ID
     */
    @TableField("merchant_id")
    private Long merchantId;
    
    /**
     * 商家名称
     */
    @TableField("merchant_name")
    private String merchantName;
    
    /**
     * 菜品ID
     */
    @TableField("dish_id")
    private Long dishId;
    
    /**
     * 菜品名称
     */
    @TableField("dish_name")
    private String dishName;
    
    /**
     * 菜品图片URL
     */
    @TableField("dish_image")
    private String dishImage;
    
    /**
     * 数量
     */
    @TableField("quantity")
    private Integer quantity;
    
    /**
     * 单价
     */
    @TableField("price")
    private BigDecimal price;
    
    /**
     * 小计金额
     */
    @TableField("subtotal")
    private BigDecimal subtotal;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}