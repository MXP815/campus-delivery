package com.campus.delivery.module.cart.service.impl;

import com.campus.delivery.module.cart.entity.Cart;
import com.campus.delivery.module.cart.mapper.CartMapper;
import com.campus.delivery.module.cart.service.CartService;
import com.campus.delivery.module.merchant.entity.Dish;
import com.campus.delivery.module.merchant.mapper.DishMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Resource
    private CartMapper cartMapper;
    
    @Resource
    private DishMapper dishMapper;

    @Override
    public List<Cart> getCartByUserId(Long userId) {
        return cartMapper.selectByUserId(userId);
    }

    @Override
    public Cart addToCart(Long userId, Long dishId, Integer quantity) {
        Cart existingCart = cartMapper.selectByUserIdAndDishId(userId, dishId);
        
        if (existingCart != null) {
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            cartMapper.updateById(existingCart);
            return existingCart;
        }
        
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            return null;
        }
        
        Cart cart = new Cart();
        cart.setUserId(userId);
        cart.setDishId(dishId);
        cart.setDishName(dish.getName());
        cart.setDescription(dish.getDescription());
        cart.setPrice(dish.getPrice());
        cart.setQuantity(quantity);
        cartMapper.insert(cart);
        
        return cart;
    }

    @Override
    public Cart updateCartItem(Long id, Integer quantity) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setQuantity(quantity);
            cartMapper.updateById(cart);
        }
        return cart;
    }

    @Override
    public void removeCartItem(Long id) {
        cartMapper.deleteById(id);
    }

    @Override
    public void clearCart(Long userId) {
        cartMapper.deleteByUserId(userId);
    }
}
