package com.cmq.service.impl;

import com.cmq.constants.StatusConstants;
import com.cmq.dto.DishCategoryDTO;
import com.cmq.entity.DishCategory;
import com.cmq.exception.BusinessException;
import com.cmq.mapper.DishCategoryMapper;
import com.cmq.service.DishCategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 菜品分类服务实现类
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DishCategoryServiceImpl implements DishCategoryService {
    
    private final DishCategoryMapper categoryMapper;
    
    @Override
    @Transactional
    public DishCategory createCategory(DishCategoryDTO categoryDTO) {
        // 检查分类名称是否已存在
        if (categoryMapper.existsByMerchantIdAndName(categoryDTO.getMerchantId(), categoryDTO.getName()) > 0) {
            throw new BusinessException("该商家下已存在相同名称的分类");
        }
        
        DishCategory category = new DishCategory();
        BeanUtils.copyProperties(categoryDTO, category);
        if (category.getStatus() == null) {
            category.setStatus(StatusConstants.ENABLED);
        }
        
        categoryMapper.insert(category);
        return category;
    }
    
    @Override
    @Transactional
    public DishCategory updateCategory(Long id, DishCategoryDTO categoryDTO) {
        DishCategory category = getCategoryById(id);
        
        // 检查分类名称是否已存在（排除当前分类）
        if (categoryMapper.existsByMerchantIdAndNameAndIdNot(
                categoryDTO.getMerchantId(), categoryDTO.getName(), id) > 0) {
            throw new BusinessException("该商家下已存在相同名称的分类");
        }
        
        BeanUtils.copyProperties(categoryDTO, category, "id", "createdAt");
        
        categoryMapper.updateById(category);
        return category;
    }
    
    @Override
    public DishCategory getCategoryById(Long id) {
        DishCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException("菜品分类不存在");
        }
        return category;
    }
    
    @Override
    public List<DishCategory> getCategoriesByMerchantId(Long merchantId) {
        return categoryMapper.findByMerchantIdOrderBySortOrderAsc(merchantId);
    }
    
    @Override
    public List<DishCategory> getActiveCategoriesByMerchantId(Long merchantId) {
        return categoryMapper.findByMerchantIdAndStatusOrderBySortOrderAsc(merchantId, StatusConstants.ENABLED);
    }
    
    @Override
    @Transactional
    public void deleteCategory(Long id) {
        if (categoryMapper.selectById(id) == null) {
            throw new BusinessException("菜品分类不存在");
        }
        // TODO: 检查是否有菜品关联此分类
        categoryMapper.deleteById(id);
    }
}