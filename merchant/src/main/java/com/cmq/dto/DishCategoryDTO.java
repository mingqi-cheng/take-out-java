package com.cmq.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * 菜品分类DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class DishCategoryDTO {
    
    private Long id;
    
    @NotNull(message = "商家ID不能为空")
    private Long merchantId;
    
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 50, message = "分类名称长度不能超过50个字符")
    private String name;
    
    @Size(max = 255, message = "分类描述长度不能超过255个字符")
    private String description;
    
    @Min(value = 0, message = "排序值不能为负数")
    private Integer sortOrder = 0;
    
    @Min(value = 0, message = "状态值错误")
    @Max(value = 1, message = "状态值错误")
    private Integer status;
}