package com.campus.delivery.module.cart.controller;

import com.campus.delivery.common.R;
import com.campus.delivery.module.cart.entity.Cart;
import com.campus.delivery.module.cart.service.CartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@Api(tags = "购物车管理")
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    private Long getUserId() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return (Long) request.getAttribute("userId");
    }

    @ApiOperation("获取购物车列表")
    @GetMapping
    public R<List<Cart>> getCartList() {
        Long userId = getUserId();
        return R.success(cartService.getCartByUserId(userId));
    }

    @ApiOperation("添加商品到购物车")
    @PostMapping
    public R<Cart> addToCart(@RequestBody Map<String, Object> data) {
        Long userId = getUserId();
        Long dishId = Long.parseLong(data.get("dishId").toString());
        Integer quantity = data.get("quantity") != null ? 
            Integer.parseInt(data.get("quantity").toString()) : 1;
        
        Cart cart = cartService.addToCart(userId, dishId, quantity);
        if (cart == null) {
            return R.error("菜品不存在");
        }
        return R.success(cart);
    }

    @ApiOperation("更新购物车商品数量")
    @PutMapping("/{id}")
    public R<Cart> updateCartItem(@PathVariable Long id, @RequestBody Map<String, Object> data) {
        Integer quantity = Integer.parseInt(data.get("quantity").toString());
        Cart cart = cartService.updateCartItem(id, quantity);
        if (cart == null) {
            return R.error("购物车项不存在");
        }
        return R.success(cart);
    }

    @ApiOperation("删除购物车商品")
    @DeleteMapping("/{id}")
    public R<Void> removeCartItem(@PathVariable Long id) {
        cartService.removeCartItem(id);
        return R.success();
    }

    @ApiOperation("清空购物车")
    @DeleteMapping("/clear")
    public R<Void> clearCart() {
        Long userId = getUserId();
        cartService.clearCart(userId);
        return R.success();
    }
}
