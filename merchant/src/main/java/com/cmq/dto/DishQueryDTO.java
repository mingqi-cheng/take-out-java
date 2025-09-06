package com.cmq.dto;

import lombok.Data;

/**
 * 菜品查询条件DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
public class DishQueryDTO extends com.cmq.dto.PageQuery {
    
    private Long merchantId; // 商家ID
    
    private Long categoryId; // 分类ID
    
    private String keyword; // 搜索关键词
    
    private Boolean isRecommended; // 是否推荐
    
    private Integer status; // 状态
}