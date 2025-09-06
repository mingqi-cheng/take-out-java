package com.cmq.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.constants.StatusConstants;
import com.cmq.dto.DishDTO;
import com.cmq.entity.Dish;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.DishMapper;
import com.cmq.service.DishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜品服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DishServiceImpl implements DishService {
    
    private final DishMapper dishMapper;
    
    @Override
    @Transactional
    public Dish createDish(DishDTO dishDTO) {
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        
        // 设置默认值
        if (dish.getStatus() == null) {
            dish.setStatus(StatusConstants.ENABLED);
        }
        if (dish.getUnit() == null || dish.getUnit().trim().isEmpty()) {
            dish.setUnit("份");
        }
        if (dish.getStock() == null) {
            dish.setStock(-1); // 无限库存
        }
        if (dish.getSalesCount() == null) {
            dish.setSalesCount(0);
        }
        if (dish.getIsRecommended() == null) {
            dish.setIsRecommended(false);
        }
        if (dish.getSortOrder() == null) {
            dish.setSortOrder(0);
        }
        
        dishMapper.insert(dish);
        return dish;
    }
    
    @Override
    @Transactional
    public Dish updateDish(Long id, DishDTO dishDTO) {
        Dish dish = getDishById(id);
        
        BeanUtils.copyProperties(dishDTO, dish, "id", "createdAt", "salesCount");
        
        dishMapper.updateById(dish);
        return dish;
    }
    
    @Override
    public Dish getDishById(Long id) {
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException("菜品不存在");
        }
        return dish;
    }
    
    @Override
    public IPage<Dish> getDishesByMerchantId(Long merchantId, Page<Dish> page) {
        return dishMapper.findByMerchantIdAndStatus(page, merchantId, StatusConstants.ENABLED);
    }
    
    @Override
    public List<Dish> getDishesByCategoryId(Long categoryId) {
        return dishMapper.findByCategoryIdAndStatusOrderBySortOrderAscIdDesc(categoryId, StatusConstants.ENABLED);
    }
    
    @Override
    public IPage<Dish> getDishesByMerchantIdAndCategoryId(Long merchantId, Long categoryId, Page<Dish> page) {
        return dishMapper.findByMerchantIdAndCategoryIdAndStatus(page, merchantId, categoryId, StatusConstants.ENABLED);
    }
    
    @Override
    public IPage<Dish> searchDishes(Long merchantId, String keyword, Page<Dish> page) {
        return dishMapper.searchDishes(page, merchantId, keyword);
    }
    
    @Override
    public List<Dish> getRecommendedDishes(Long merchantId) {
        return dishMapper.findByMerchantIdAndIsRecommendedAndStatusOrderBySortOrderAscIdDesc(
                merchantId, true, StatusConstants.ENABLED);
    }
    
    @Override
    @Transactional
    public void enableDish(Long id) {
        Dish dish = getDishById(id);
        dish.setStatus(StatusConstants.ENABLED);
        dishMapper.updateById(dish);
    }
    
    @Override
    @Transactional
    public void disableDish(Long id) {
        Dish dish = getDishById(id);
        dish.setStatus(StatusConstants.DISABLED);
        dishMapper.updateById(dish);
    }
    
    @Override
    @Transactional
    public void deleteDish(Long id) {
        if (dishMapper.selectById(id) == null) {
            throw new BusinessException("菜品不存在");
        }
        dishMapper.deleteById(id);
    }
    
    @Override
    public long countByMerchantId(Long merchantId) {
        return dishMapper.countByMerchantIdAndStatus(merchantId, StatusConstants.ENABLED);
    }
}