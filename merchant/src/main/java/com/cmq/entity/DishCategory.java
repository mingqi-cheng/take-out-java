package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cmq.constants.StatusConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 菜品分类实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dish_categories")
public class DishCategory extends com.cmq.entity.BaseEntity {
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 分类描述
     */
    private String description;
    
    /**
     * 排序
     */
    private Integer sortOrder = 0;
    
    /**
     * 状态: 0-禁用 1-启用
     */
    private Integer status = StatusConstants.ENABLED;
}