package com.cmq.service.impl;

import com.cmq.dto.CartItemDTO;
import com.cmq.entity.CartItem;
import com.cmq.service.CartService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 购物车服务实现类
 * 
 * 注意：在实际生产环境中，购物车数据应该存储在Redis或数据库中
 * 这里使用内存存储仅用于演示目的
 */
@Service
public class CartServiceImpl implements CartService {
    
    // 使用内存存储购物车数据（仅用于演示）
    private final ConcurrentHashMap<Long, List<CartItem>> userCarts = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    @Override
    public CartItem addItemToCart(Long userId, CartItemDTO cartItemDTO) {
        // 获取用户的购物车，如果不存在则创建一个新的
        List<CartItem> cart = userCarts.computeIfAbsent(userId, k -> new ArrayList<>());
        
        // 检查商品是否已存在于购物车中
        for (CartItem item : cart) {
            if (item.getDishId().equals(cartItemDTO.getDishId())) {
                // 如果已存在，更新数量和小计
                int newQuantity = item.getQuantity() + cartItemDTO.getQuantity();
                item.setQuantity(newQuantity);
                item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(newQuantity)));
                item.setUpdatedAt(LocalDateTime.now());
                return item;
            }
        }
        
        // 如果不存在，创建新的购物车项
        CartItem newItem = new CartItem();
        newItem.setId(idGenerator.getAndIncrement());
        newItem.setUserId(userId);
        newItem.setDishId(cartItemDTO.getDishId());
        newItem.setDishName(cartItemDTO.getDishName());
        newItem.setDishImage(cartItemDTO.getDishImage());
        newItem.setQuantity(cartItemDTO.getQuantity());
        newItem.setPrice(cartItemDTO.getPrice());
        newItem.setSubtotal(cartItemDTO.getPrice().multiply(BigDecimal.valueOf(cartItemDTO.getQuantity())));
        newItem.setCreatedAt(LocalDateTime.now());
        newItem.setUpdatedAt(LocalDateTime.now());
        
        cart.add(newItem);
        return newItem;
    }
    
    @Override
    public CartItem updateItemQuantity(Long userId, Long dishId, Integer quantity) {
        List<CartItem> cart = userCarts.get(userId);
        if (cart == null) {
            throw new RuntimeException("购物车为空");
        }
        
        for (CartItem item : cart) {
            if (item.getDishId().equals(dishId)) {
                if (quantity <= 0) {
                    // 如果数量小于等于0，从购物车中移除
                    cart.remove(item);
                    return null;
                } else {
                    // 更新数量和小计
                    item.setQuantity(quantity);
                    item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(quantity)));
                    item.setUpdatedAt(LocalDateTime.now());
                    return item;
                }
            }
        }
        
        throw new RuntimeException("购物车中未找到该商品");
    }
    
    @Override
    public void removeItemFromCart(Long userId, Long dishId) {
        List<CartItem> cart = userCarts.get(userId);
        if (cart == null) {
            return;
        }
        
        cart.removeIf(item -> item.getDishId().equals(dishId));
    }
    
    @Override
    public void clearCart(Long userId) {
        List<CartItem> cart = userCarts.get(userId);
        if (cart != null) {
            cart.clear();
        }
    }
    
    @Override
    public List<CartItem> getCartItems(Long userId) {
        List<CartItem> cart = userCarts.get(userId);
        if (cart == null) {
            return new ArrayList<>();
        }
        return new ArrayList<>(cart);
    }
    
    @Override
    public Integer getCartItemCount(Long userId) {
        List<CartItem> cart = userCarts.get(userId);
        if (cart == null) {
            return 0;
        }
        
        return cart.stream().mapToInt(CartItem::getQuantity).sum();
    }
}