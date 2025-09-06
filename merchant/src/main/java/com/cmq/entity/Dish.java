package com.cmq.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.cmq.constants.StatusConstants;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 菜品实体类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("dishes")
public class Dish extends com.cmq.entity.BaseEntity {
    
    /**
     * 商家ID
     */
    private Long merchantId;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品描述
     */
    private String description;
    
    /**
     * 菜品图片
     */
    private String imageUrl;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 单位
     */
    private String unit = "份";
    
    /**
     * 库存，-1表示无限
     */
    private Integer stock = -1;
    
    /**
     * 销量
     */
    private Integer salesCount = 0;
    
    /**
     * 评分
     */
    private BigDecimal rating = BigDecimal.ZERO;
    
    /**
     * 是否推荐
     */
    private Boolean isRecommended = false;
    
    /**
     * 状态: 0-下架 1-上架
     */
    private Integer status = StatusConstants.ENABLED;
    
    /**
     * 排序
     */
    private Integer sortOrder = 0;
}