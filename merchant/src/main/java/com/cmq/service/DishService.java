package com.cmq.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.dto.DishDTO;
import com.cmq.entity.Dish;

import java.util.List;

/**
 * 菜品服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface DishService {
    
    /**
     * 创建菜品
     */
    Dish createDish(DishDTO dishDTO);
    
    /**
     * 更新菜品
     */
    Dish updateDish(Long id, DishDTO dishDTO);
    
    /**
     * 根据ID获取菜品
     */
    Dish getDishById(Long id);
    
    /**
     * 分页查询商家菜品
     */
    IPage<Dish> getDishesByMerchantId(Long merchantId, Page<Dish> page);
    
    /**
     * 根据分类ID查询菜品
     */
    List<Dish> getDishesByCategoryId(Long categoryId);
    
    /**
     * 根据商家ID和分类ID分页查询菜品
     */
    IPage<Dish> getDishesByMerchantIdAndCategoryId(Long merchantId, Long categoryId, Page<Dish> page);
    
    /**
     * 搜索菜品
     */
    IPage<Dish> searchDishes(Long merchantId, String keyword, Page<Dish> page);
    
    /**
     * 获取推荐菜品
     */
    List<Dish> getRecommendedDishes(Long merchantId);
    
    /**
     * 上架菜品
     */
    void enableDish(Long id);
    
    /**
     * 下架菜品
     */
    void disableDish(Long id);
    
    /**
     * 删除菜品
     */
    void deleteDish(Long id);
    
    /**
     * 统计商家菜品数量
     */
    long countByMerchantId(Long merchantId);
}