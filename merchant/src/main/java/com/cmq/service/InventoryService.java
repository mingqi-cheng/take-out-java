package com.cmq.service;

import java.util.Map;

/**
 * 库存管理服务接口
 */
public interface InventoryService {
    
    /**
     * 扣减库存
     * @param dishQuantities 菜品ID和数量的映射
     * @throws com.cmq.exception.BusinessException 库存不足时抛出异常
     */
    void deductInventory(Map<Long, Integer> dishQuantities);
    
    /**
     * 恢复库存
     * @param dishQuantities 菜品ID和数量的映射
     */
    void restoreInventory(Map<Long, Integer> dishQuantities);
}