package com.campus.delivery.module.cart.service;

import com.campus.delivery.module.cart.entity.Cart;

import java.util.List;

public interface CartService {

    List<Cart> getCartByUserId(Long userId);
    
    Cart addToCart(Long userId, Long dishId, Integer quantity);
    
    Cart updateCartItem(Long id, Integer quantity);
    
    void removeCartItem(Long id);
    
    void clearCart(Long userId);
}
