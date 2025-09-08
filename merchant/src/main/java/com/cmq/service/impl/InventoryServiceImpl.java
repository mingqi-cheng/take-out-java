package com.cmq.service.impl;

import com.cmq.entity.Dish;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.DishMapper;
import com.cmq.service.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 库存管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    
    private final DishMapper dishMapper;
    
    @Override
    @Transactional
    public void deductInventory(Map<Long, Integer> dishQuantities) {
        for (Map.Entry<Long, Integer> entry : dishQuantities.entrySet()) {
            Long dishId = entry.getKey();
            Integer quantity = entry.getValue();
            
            // 查询菜品信息
            Dish dish = dishMapper.selectById(dishId);
            if (dish == null) {
                throw new BusinessException("菜品不存在: " + dishId);
            }
            
            // 检查库存（-1表示无限库存）
            if (dish.getStock() != -1 && dish.getStock() < quantity) {
                throw new BusinessException("菜品库存不足: " + dish.getName());
            }
            
            // 扣减库存（无限库存不扣减）
            if (dish.getStock() != -1) {
                dish.setStock(dish.getStock() - quantity);
                dishMapper.updateById(dish);
            }
            
            log.info("扣减菜品库存: {} - {} = 剩余{}", dish.getName(), quantity, dish.getStock());
        }
    }
    
    @Override
    @Transactional
    public void restoreInventory(Map<Long, Integer> dishQuantities) {
        for (Map.Entry<Long, Integer> entry : dishQuantities.entrySet()) {
            Long dishId = entry.getKey();
            Integer quantity = entry.getValue();
            
            // 查询菜品信息
            Dish dish = dishMapper.selectById(dishId);
            if (dish == null) {
                log.warn("菜品不存在，无法恢复库存: {}", dishId);
                continue;
            }
            
            // 恢复库存（无限库存不恢复）
            if (dish.getStock() != -1) {
                dish.setStock(dish.getStock() + quantity);
                dishMapper.updateById(dish);
            }
            
            log.info("恢复菜品库存: {} + {} = 剩余{}", dish.getName(), quantity, dish.getStock());
        }
    }
}