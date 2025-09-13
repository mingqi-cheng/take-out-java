package com.cmq.vo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 菜品销售排行VO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class DishRankingVO {
    /**
     * 菜品ID
     */
    private Long id;
    
    /**
     * 菜品名称
     */
    private String name;
    
    /**
     * 菜品价格
     */
    private BigDecimal price;
    
    /**
     * 销售数量
     */
    private Integer salesCount;
}