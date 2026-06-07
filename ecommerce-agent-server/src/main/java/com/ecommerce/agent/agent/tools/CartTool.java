package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.dto.response.CartItemResponse;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.CartService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 购物车工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CartTool {

    private final CartService cartService;

    /**
     * 添加商品到购物车
     */
    @Tool("添加商品到购物车，参数：skuId-SKU ID，quantity-数量")
    public String addToCart(Long skuId, Integer quantity) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录后再添加购物车";
            }
            cartService.addToCart(userId, null, skuId, quantity);
            return "成功添加 " + quantity + " 件商品到购物车";
        } catch (Exception e) {
            log.error("Add to cart failed: skuId={}, quantity={}", skuId, quantity, e);
            return "添加购物车失败: " + e.getMessage();
        }
    }

    /**
     * 获取用户购物车
     */
    @Tool("查询当前用户的购物车内容")
    public String getUserCart() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录后再查看购物车";
            }
            List<CartItemResponse> items = cartService.getCartItems(userId);
            if (items == null || items.isEmpty()) {
                return "购物车是空的";
            }

            StringBuilder sb = new StringBuilder("您的购物车:\n");
            int totalItems = 0;
            for (CartItemResponse item : items) {
                sb.append("- ").append(item.getProductName())
                  .append(" (").append(item.getSkuName()).append(")")
                  .append(" x").append(item.getQuantity())
                  .append(" = ¥").append(item.getTotalPrice())
                  .append("\n");
                totalItems += item.getQuantity();
            }
            sb.append("共 ").append(items.size()).append(" 种商品，").append(totalItems).append(" 件");
            return sb.toString();
        } catch (Exception e) {
            log.error("Get user cart failed", e);
            return "查询购物车失败: " + e.getMessage();
        }
    }

    /**
     * 更新购物车商品数量
     */
    @Tool("修改购物车商品数量，参数：cartItemId-购物车项ID，quantity-新数量")
    public String updateCartItem(Long cartItemId, Integer quantity) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            if (quantity <= 0) {
                cartService.removeCartItem(userId, cartItemId);
                return "已从购物车移除该商品";
            }
            cartService.updateCartItemQuantity(userId, cartItemId, quantity);
            return "已更新数量为 " + quantity;
        } catch (Exception e) {
            log.error("Update cart item failed: cartItemId={}, quantity={}", cartItemId, quantity, e);
            return "更新失败: " + e.getMessage();
        }
    }

    /**
     * 删除购物车商品
     */
    @Tool("删除购物车中的商品，参数：cartItemId-购物车项ID")
    public String removeCartItem(Long cartItemId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            cartService.removeCartItem(userId, cartItemId);
            return "已从购物车移除";
        } catch (Exception e) {
            log.error("Remove cart item failed: cartItemId={}", cartItemId, e);
            return "删除失败: " + e.getMessage();
        }
    }

    /**
     * 清空购物车
     */
    @Tool("清空当前用户的购物车")
    public String clearCart() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            cartService.clearCart(userId);
            return "购物车已清空";
        } catch (Exception e) {
            log.error("Clear cart failed", e);
            return "清空失败: " + e.getMessage();
        }
    }
}
