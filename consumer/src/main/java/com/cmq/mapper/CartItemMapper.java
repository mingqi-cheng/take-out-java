package com.cmq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cmq.entity.CartItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Delete;

import java.util.List;

/**
 * 购物车项Mapper接口
 */
@Mapper
public interface CartItemMapper extends BaseMapper<CartItem> {
    
    /**
     * 根据用户ID查询购物车项
     */
    @Select("SELECT * FROM cart_items WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<CartItem> findByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和菜品ID查询购物车项
     */
    @Select("SELECT * FROM cart_items WHERE user_id = #{userId} AND dish_id = #{dishId}")
    CartItem findByUserIdAndDishId(@Param("userId") Long userId, @Param("dishId") Long dishId);
    
    /**
     * 根据用户ID删除购物车项
     */
    @Delete("DELETE FROM cart_items WHERE user_id = #{userId}")
    void deleteByUserId(@Param("userId") Long userId);
    
    /**
     * 根据用户ID和菜品ID删除购物车项
     */
    @Delete("DELETE FROM cart_items WHERE user_id = #{userId} AND dish_id = #{dishId}")
    void deleteByUserIdAndDishId(@Param("userId") Long userId, @Param("dishId") Long dishId);
    
    /**
     * 统计用户购物车项数量
     */
    @Select("SELECT SUM(quantity) FROM cart_items WHERE user_id = #{userId}")
    Integer countByUserId(@Param("userId") Long userId);
}