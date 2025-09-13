package com.cmq.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 菜品排行DTO
 *
 * @author cmq
 * @CreateTime: 2025-09-12
 */
@Data
public class DishRankingDTO {
    private Long dishId;
    private String dishName;
    private Long totalSales;
    
    public DishRankingDTO() {
    }
    
    public DishRankingDTO(Long dishId, String dishName, Long totalSales) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.totalSales = totalSales;
    }
}