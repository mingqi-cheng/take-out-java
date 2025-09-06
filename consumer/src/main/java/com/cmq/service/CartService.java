package com.cmq.service;

import com.cmq.dto.CartItemDTO;
import com.cmq.entity.CartItem;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {
    
    /**
     * 添加商品到购物车
     * 
     * @param userId 用户ID
     * @param cartItemDTO 购物车项DTO
     * @return 添加的购物车项
     */
    CartItem addItemToCart(Long userId, CartItemDTO cartItemDTO);
    
    /**
     * 更新购物车项数量
     * 
     * @param userId 用户ID
     * @param dishId 菜品ID
     * @param quantity 数量
     * @return 更新后的购物车项
     */
    CartItem updateItemQuantity(Long userId, Long dishId, Integer quantity);
    
    /**
     * 从购物车中移除商品
     * 
     * @param userId 用户ID
     * @param dishId 菜品ID
     */
    void removeItemFromCart(Long userId, Long dishId);
    
    /**
     * 清空购物车
     * 
     * @param userId 用户ID
     */
    void clearCart(Long userId);
    
    /**
     * 获取用户购物车中的所有商品
     * 
     * @param userId 用户ID
     * @return 购物车项列表
     */
    List<CartItem> getCartItems(Long userId);
    
    /**
     * 获取购物车商品数量
     * 
     * @param userId 用户ID
     * @return 商品数量
     */
    Integer getCartItemCount(Long userId);
}