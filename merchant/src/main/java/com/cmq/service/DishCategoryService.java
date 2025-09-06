package com.cmq.service;

import com.cmq.dto.DishCategoryDTO;
import com.cmq.entity.DishCategory;

import java.util.List;

/**
 * 菜品分类服务接口
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
public interface DishCategoryService {
    
    /**
     * 创建菜品分类
     */
    DishCategory createCategory(DishCategoryDTO categoryDTO);
    
    /**
     * 更新菜品分类
     */
    DishCategory updateCategory(Long id, DishCategoryDTO categoryDTO);
    
    /**
     * 根据ID获取分类
     */
    DishCategory getCategoryById(Long id);
    
    /**
     * 根据商家ID获取分类列表
     */
    List<DishCategory> getCategoriesByMerchantId(Long merchantId);
    
    /**
     * 根据商家ID获取启用的分类列表
     */
    List<DishCategory> getActiveCategoriesByMerchantId(Long merchantId);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
}