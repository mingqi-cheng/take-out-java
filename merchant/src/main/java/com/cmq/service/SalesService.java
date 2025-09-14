package com.cmq.service;

import java.util.Map;

/**
 * 销量服务接口
 */
public interface SalesService {
    
    /**
     * 增加商家和菜品销量
     * 
     * @param merchantId 商家ID
     * @param dishQuantities 菜品ID和数量的映射
     */
    void increaseSales(Long merchantId, Map<Long, Integer> dishQuantities);
}