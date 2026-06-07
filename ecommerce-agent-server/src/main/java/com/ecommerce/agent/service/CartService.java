package com.ecommerce.agent.service;

import com.ecommerce.agent.dto.request.AddToCartRequest;
import com.ecommerce.agent.dto.response.CartItemResponse;
import com.ecommerce.agent.dto.response.CartResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车服务接口
 */
public interface CartService {

    /**
     * 加入购物车（新接口）
     */
    void addToCart(Long userId, AddToCartRequest request);

    /**
     * 加入购物车
     */
    void addToCart(Long userId, Long productId, Long skuId, int quantity);

    /**
     * 移除商品
     */
    void removeFromCart(Long userId, List<Long> cartItemIds);

    /**
     * 移除单个商品
     */
    void removeCartItem(Long userId, Long cartItemId);

    /**
     * 修改数量
     */
    void updateCartItemQuantity(Long userId, Long cartItemId, int quantity);

    /**
     * 更新购物车项
     */
    void updateCartItem(Long userId, Long cartItemId, Integer quantity);

    /**
     * 获取购物车列表
     */
    List<CartItemResponse> getCartItems(Long userId);

    /**
     * 查询用户购物车
     */
    List<CartResponse> getUserCart(Long userId);

    /**
     * 清空指定商品
     */
    void clearCart(Long userId, List<Long> cartItemIds);

    /**
     * 清空购物车
     */
    void clearCart(Long userId);

    /**
     * 计算总价
     */
    BigDecimal calculateCartTotal(Long userId, List<Long> cartItemIds);

    /**
     * 计算选中项总价
     */
    String calculateSelectedTotal(Long userId, List<Long> cartItemIds);

    /**
     * 选中/取消选中
     */
    void checkCartItem(Long userId, Long cartItemId, boolean checked);

    /**
     * 获取购物车项详情
     */
    CartItemResponse getCartItem(Long cartItemId);
}
