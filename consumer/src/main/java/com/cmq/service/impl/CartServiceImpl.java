package com.cmq.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.cmq.dto.CartItemDTO;
import com.cmq.entity.CartItem;
import com.cmq.mapper.CartItemMapper;
import com.cmq.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 购物车服务实现类
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {
    
    private final CartItemMapper cartItemMapper;
    
    @Override
    @Transactional
    public CartItem addItemToCart(Long userId, CartItemDTO cartItemDTO) {
        // 检查商品是否已存在于购物车中
        CartItem existingItem = cartItemMapper.findByUserIdAndDishId(userId, cartItemDTO.getDishId());
        
        if (existingItem != null) {
            // 如果已存在，更新数量和小计
            int newQuantity = existingItem.getQuantity() + cartItemDTO.getQuantity();
            existingItem.setQuantity(newQuantity);
            existingItem.setSubtotal(existingItem.getPrice().multiply(BigDecimal.valueOf(newQuantity)));
            existingItem.setUpdatedAt(LocalDateTime.now());
            cartItemMapper.updateById(existingItem);
            return existingItem;
        } else {
            // 如果不存在，创建新的购物车项
            CartItem newItem = new CartItem();
            newItem.setUserId(userId);
            newItem.setDishId(cartItemDTO.getDishId());
            newItem.setDishName(cartItemDTO.getDishName());
            newItem.setDishImage(cartItemDTO.getDishImage());
            newItem.setMerchantId(cartItemDTO.getMerchant_id());
            newItem.setMerchantName(cartItemDTO.getMerchantName());
            
            newItem.setQuantity(cartItemDTO.getQuantity());
            newItem.setPrice(cartItemDTO.getPrice());
            newItem.setSubtotal(cartItemDTO.getPrice().multiply(BigDecimal.valueOf(cartItemDTO.getQuantity())));
            newItem.setCreatedAt(LocalDateTime.now());
            newItem.setUpdatedAt(LocalDateTime.now());
            
            cartItemMapper.insert(newItem);
            return newItem;
        }
    }
    
    @Override
    @Transactional
    public CartItem updateItemQuantity(Long userId, Long dishId, Integer quantity) {
        CartItem item = cartItemMapper.findByUserIdAndDishId(userId, dishId);
        if (item == null) {
            throw new RuntimeException("购物车中未找到该商品");
        }
        
        if (quantity <= 0) {
            // 如果数量小于等于0，从购物车中移除
            cartItemMapper.deleteByUserIdAndDishId(userId, dishId);
            return null;
        } else {
            // 更新数量和小计
            item.setQuantity(quantity);
            item.setSubtotal(item.getPrice().multiply(BigDecimal.valueOf(quantity)));
            item.setUpdatedAt(LocalDateTime.now());
            cartItemMapper.updateById(item);
            return item;
        }
    }
    
    @Override
    @Transactional
    public void removeItemFromCart(Long userId, Long dishId) {
        cartItemMapper.deleteByUserIdAndDishId(userId, dishId);
    }
    
    @Override
    @Transactional
    public void clearCart(Long userId) {
        cartItemMapper.deleteByUserId(userId);
    }
    
    @Override
    public List<CartItem> getCartItems(Long userId) {
        return cartItemMapper.findByUserId(userId);
    }
    
    @Override
    public Integer getCartItemCount(Long userId) {
        Integer count = cartItemMapper.countByUserId(userId);
        return count != null ? count : 0;
    }
}