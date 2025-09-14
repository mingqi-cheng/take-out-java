package com.cmq.controller;

import com.cmq.dto.CartItemDTO;
import com.cmq.entity.CartItem;
import com.cmq.service.CartService;
import com.cmq.vo.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 *
 * @author cmq
 * @CreateTime: 2025-09-06
 */
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    
    private final CartService cartService;
    
    /**
     * 添加商品到购物车
     */
    @PostMapping("/items")
    public R<CartItem> addItemToCart(@RequestHeader("X-User-Id") Long userId,
                                     @RequestBody CartItemDTO cartItemDTO) {
        CartItem cartItem = cartService.addItemToCart(userId, cartItemDTO);

        return R.success("商品已添加到购物车", cartItem);
    }
    
    /**
     * 更新购物车项数量
     */
    @PutMapping("/items/{dishId}")
    public R<CartItem> updateItemQuantity(@RequestHeader("X-User-Id") Long userId,
                                          @PathVariable Long dishId,
                                          @RequestParam Integer quantity) {
        CartItem cartItem = cartService.updateItemQuantity(userId, dishId, quantity);
        return R.success("购物车项已更新", cartItem);
    }
    
    /**
     * 从购物车中移除商品
     */
    @DeleteMapping("/items/{dishId}")
    public R<String> removeItemFromCart(@RequestHeader("X-User-Id") Long userId,
                                        @PathVariable Long dishId) {
        cartService.removeItemFromCart(userId, dishId);
        return R.success("商品已从购物车中移除");
    }
    
    /**
     * 清空购物车
     */
    @DeleteMapping
    public R<String> clearCart(@RequestHeader("X-User-Id") Long userId) {
        cartService.clearCart(userId);
        return R.success("购物车已清空");
    }
    
    /**
     * 获取用户购物车中的所有商品
     */
    @GetMapping("/items")
    public R<List<CartItem>> getCartItems(@RequestHeader("X-User-Id") Long userId) {
        List<CartItem> cartItems = cartService.getCartItems(userId);
        return R.success(cartItems);
    }
    
    /**
     * 获取购物车商品数量
     */
    @GetMapping("/count")
    public R<Integer> getCartItemCount(@RequestHeader("X-User-Id") Long userId) {
        Integer count = cartService.getCartItemCount(userId);
        return R.success(count);
    }
}