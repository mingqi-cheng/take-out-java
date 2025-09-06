package com.cmq.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cmq.dto.DishDTO;
import com.cmq.entity.Dish;
import com.cmq.service.DishService;
import com.cmq.vo.R;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品管理控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-05
 */
@RestController
@RequestMapping("/api/dishes")
@RequiredArgsConstructor
public class DishController {
    
    private final DishService dishService;
    
    /**
     * 创建菜品
     */
    @PostMapping
    public R<Dish> createDish(@Valid @RequestBody DishDTO dishDTO) {
        Dish dish = dishService.createDish(dishDTO);
        return R.success("菜品创建成功", dish);
    }
    
    /**
     * 更新菜品
     */
    @PutMapping("/{id}")
    public R<Dish> updateDish(@PathVariable Long id, @Valid @RequestBody DishDTO dishDTO) {
        Dish dish = dishService.updateDish(id, dishDTO);
        return R.success("菜品更新成功", dish);
    }
    
    /**
     * 根据ID获取菜品
     */
    @GetMapping("/{id}")
    public R<Dish> getDish(@PathVariable Long id) {
        Dish dish = dishService.getDishById(id);
        return R.success(dish);
    }
    
    /**
     * 分页查询商家菜品
     */
    @GetMapping
    public R<IPage<Dish>> getDishes(
            @RequestParam Long merchantId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        
        Page<Dish> pageParam = new Page<>(page, size);
        System.out.println(" 4565646---------");
        IPage<Dish> result;
        if (keyword != null && !keyword.trim().isEmpty()) {
            // 搜索菜品
            result = dishService.searchDishes(merchantId, keyword.trim(), pageParam);
        } else if (categoryId != null) {
            // 按分类查询
            result = dishService.getDishesByMerchantIdAndCategoryId(merchantId, categoryId, pageParam);
        } else {
            // 查询所有菜品
            result = dishService.getDishesByMerchantId(merchantId, pageParam);
        }
        
        return R.success(result);
    }
    
    /**
     * 根据分类ID查询菜品
     */
    @GetMapping("/category/{categoryId}")
    public R<List<Dish>> getDishesByCategory(@PathVariable Long categoryId) {
        List<Dish> dishes = dishService.getDishesByCategoryId(categoryId);
        return R.success(dishes);
    }
    
    /**
     * 获取推荐菜品
     */
    @GetMapping("/recommended")
    public R<List<Dish>> getRecommendedDishes(@RequestParam Long merchantId) {
        List<Dish> dishes = dishService.getRecommendedDishes(merchantId);
        return R.success(dishes);
    }
    
    /**
     * 上架菜品
     */
    @PutMapping("/{id}/enable")
    public R<String> enableDish(@PathVariable Long id) {
        dishService.enableDish(id);
        return R.success("菜品上架成功");
    }
    
    /**
     * 下架菜品
     */
    @PutMapping("/{id}/disable")
    public R<String> disableDish(@PathVariable Long id) {
        dishService.disableDish(id);
        return R.success("菜品下架成功");
    }
    
    /**
     * 删除菜品
     */
    @DeleteMapping("/{id}")
    public R<String> deleteDish(@PathVariable Long id) {
        dishService.deleteDish(id);
        return R.success("菜品删除成功");
    }
    
    /**
     * 统计商家菜品数量
     */
    @GetMapping("/count")
    public R<Long> countDishes(@RequestParam Long merchantId) {
        long count = dishService.countByMerchantId(merchantId);
        return R.success(count);
    }
}