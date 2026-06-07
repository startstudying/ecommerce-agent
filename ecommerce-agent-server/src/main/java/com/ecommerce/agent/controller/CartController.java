package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.request.AddToCartRequest;
import com.ecommerce.agent.dto.request.UpdateCartItemRequest;
import com.ecommerce.agent.dto.response.CartResponse;
import com.ecommerce.agent.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 购物车控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<Void> addToCart(@RequestBody AddToCartRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} add to cart: skuId={}, quantity={}", userId, request.getSkuId(), request.getQuantity());
        cartService.addToCart(userId, request);
        return Result.ok();
    }

    /**
     * 查询用户购物车
     */
    @GetMapping("")
    public Result<List<CartResponse>> getUserCart() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<CartResponse> responses = cartService.getUserCart(userId);
        return Result.ok(responses);
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/item/{cartItemId}")
    public Result<Void> updateCartItem(
            @PathVariable Long cartItemId,
            @RequestBody UpdateCartItemRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} update cart item {} to quantity {}", userId, cartItemId, request.getQuantity());
        cartService.updateCartItem(userId, cartItemId, request.getQuantity());
        return Result.ok();
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/item/{cartItemId}")
    public Result<Void> removeCartItem(@PathVariable Long cartItemId) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} remove cart item {}", userId, cartItemId);
        cartService.removeCartItem(userId, cartItemId);
        return Result.ok();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    public Result<Void> clearCart() {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} clear cart", userId);
        cartService.clearCart(userId);
        return Result.ok();
    }

    /**
     * 获取购物车选中项总价
     */
    @GetMapping("/total")
    public Result<String> getCartTotal(@RequestParam List<Long> cartItemIds) {
        Long userId = StpUtil.getLoginIdAsLong();
        String total = cartService.calculateSelectedTotal(userId, cartItemIds);
        return Result.ok(total);
    }
}
