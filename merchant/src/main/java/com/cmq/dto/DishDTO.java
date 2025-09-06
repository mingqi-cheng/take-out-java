package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class DishDTO {
    
    private Long id;
    
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;
    
    private Long categoryId;
    
    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 100, message = "菜品名称长度不能超过100个字符")
    private String name;
    
    @Size(max = 1000, message = "菜品描述长度不能超过1000个字符")
    private String description;
    
    private String imageUrl;
    
    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    @Digits(integer = 6, fraction = 2, message = "价格格式不正确")
    private BigDecimal price;
    
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    @Digits(integer = 6, fraction = 2, message = "原价格式不正确")
    private BigDecimal originalPrice;
    
    @Size(max = 20, message = "单位长度不能超过20个字符")
    private String unit = "份";
    
    @Min(value = -1, message = "库存值错误")
    private Integer stock = -1;
    
    private Boolean isRecommended = false;
    
    @Min(value = 0, message = "状态值错误")
    @Max(value = 1, message = "状态值错误")
    private Integer status;
    
    @Min(value = 0, message = "排序值不能为负数")
    private Integer sortOrder = 0;
}