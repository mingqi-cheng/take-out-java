package com.cmq.service.impl;

import com.cmq.mapper.DishMapper;
import com.cmq.mapper.MerchantMapper;
import com.cmq.service.SalesService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * 销量服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesServiceImpl implements SalesService {
    
    private final MerchantMapper merchantMapper;
    private final DishMapper dishMapper;
    
    @Override
    @Transactional
    public void increaseSales(Long merchantId, Map<Long, Integer> dishQuantities) {
        try {
            // 增加商家销量（增加1）
            merchantMapper.increaseSalesCount(merchantId, 1);
            System.err.println(dishQuantities.size());
            // 增加每个菜品的销量
            for (Map.Entry<Long, Integer> entry : dishQuantities.entrySet()) {
                Long dishId = entry.getKey();
                Integer quantity = entry.getValue();
                System.err.println(dishId+"-----------"+quantity);
                dishMapper.increaseSalesCount(dishId, quantity);
            }
            
            log.info("销量更新成功: 商家ID={}, 菜品销量={}", merchantId, dishQuantities);
        } catch (Exception e) {
            log.error("销量更新失败: {}", e.getMessage(), e);
            throw e;
        }
    }
}