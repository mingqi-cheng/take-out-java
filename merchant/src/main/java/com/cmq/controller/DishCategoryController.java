package com.cmq.controller;

import com.cmq.dto.DishCategoryDTO;
import com.cmq.entity.DishCategory;
import com.cmq.service.DishCategoryService;
import com.cmq.vo.R;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品分类管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class DishCategoryController {

    private final DishCategoryService categoryService;


    @PostMapping
    public R<DishCategory> createCategory(@Valid @RequestBody DishCategoryDTO categoryDTO) {
        DishCategory category = categoryService.createCategory(categoryDTO);
        return R.success("分类创建成功", category);
    }


    @PutMapping("/{id}")
    public R<DishCategory> updateCategory(@PathVariable Long id,
                                          @Valid @RequestBody DishCategoryDTO categoryDTO) {
        DishCategory category = categoryService.updateCategory(id, categoryDTO);
        return R.success("分类更新成功", category);
    }


    @GetMapping("/{id}")
    public R<DishCategory> getCategory(@PathVariable Long id) {
        DishCategory category = categoryService.getCategoryById(id);
        return R.success(category);
    }


    @GetMapping("/merchant/{merchantId}")
    public R<List<DishCategory>> getCategoriesByMerchantId(@PathVariable Long merchantId) {
        List<DishCategory> categories = categoryService.getCategoriesByMerchantId(merchantId);
        return R.success(categories);
    }


    @GetMapping("/merchant/{merchantId}/active")
    public R<List<DishCategory>> getActiveCategoriesByMerchantId(@PathVariable Long merchantId) {
        List<DishCategory> categories = categoryService.getActiveCategoriesByMerchantId(merchantId);
        return R.success(categories);
    }


    @DeleteMapping("/{id}")
    public R<String> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.success("分类删除成功");
    }
}