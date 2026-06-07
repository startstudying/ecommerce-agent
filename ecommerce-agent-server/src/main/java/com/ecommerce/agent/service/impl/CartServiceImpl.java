package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.dto.request.AddToCartRequest;
import com.ecommerce.agent.dto.response.CartItemResponse;
import com.ecommerce.agent.dto.response.CartResponse;
import com.ecommerce.agent.entity.Cart;
import com.ecommerce.agent.entity.CartItem;
import com.ecommerce.agent.entity.Product;
import com.ecommerce.agent.entity.ProductSku;
import com.ecommerce.agent.mapper.CartItemMapper;
import com.ecommerce.agent.mapper.CartMapper;
import com.ecommerce.agent.mapper.ProductMapper;
import com.ecommerce.agent.mapper.ProductSkuMapper;
import com.ecommerce.agent.service.CartService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 购物车服务实现（完整版）
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;
    private final ProductSkuMapper productSkuMapper;

    @Override
    public void addToCart(Long userId, AddToCartRequest request) {
        if (request.getSkuId() == null || request.getQuantity() == null || request.getQuantity() <= 0) {
            return;
        }
        ProductSku sku = productSkuMapper.selectById(request.getSkuId());
        if (sku == null) {
            return;
        }
        addToCart(userId, sku.getProductId(), request.getSkuId(), request.getQuantity());
    }

    @Override
    public void addToCart(Long userId, Long productId, Long skuId, int quantity) {
        Cart cart = getOrCreateCart(userId);

        CartItem existItem = cartItemMapper.selectOne(
                new LambdaQueryWrapper<CartItem>()
                        .eq(CartItem::getCartId, cart.getId())
                        .eq(CartItem::getSkuId, skuId)
        );

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        if (existItem != null) {
            existItem.setQuantity(existItem.getQuantity() + quantity);
            existItem.setUpdatedAt(LocalDateTime.now());
            cartItemMapper.updateById(existItem);
        } else {
            CartItem item = new CartItem();
            item.setTenantId(tenantId);
            item.setShopId(shopId);
            item.setCartId(cart.getId());
            item.setProductId(productId);
            item.setSkuId(skuId);
            item.setQuantity(quantity);
            item.setChecked(1);
            item.setCreatedAt(LocalDateTime.now());
            item.setUpdatedAt(LocalDateTime.now());
            cartItemMapper.insert(item);
        }
    }

    @Override
    public void removeFromCart(Long userId, List<Long> cartItemIds) {
        Cart cart = getOrCreateCart(userId);
        for (Long itemId : cartItemIds) {
            CartItem item = cartItemMapper.selectById(itemId);
            if (item != null && item.getCartId().equals(cart.getId())) {
                cartItemMapper.deleteById(itemId);
            }
        }
    }

    @Override
    public void removeCartItem(Long userId, Long cartItemId) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item != null && item.getCartId().equals(cart.getId())) {
            cartItemMapper.deleteById(cartItemId);
        }
    }

    @Override
    public void updateCartItemQuantity(Long userId, Long cartItemId, int quantity) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getCartId().equals(cart.getId())) {
            return;
        }
        if (quantity <= 0) {
            cartItemMapper.deleteById(cartItemId);
            return;
        }
        item.setQuantity(quantity);
        item.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.updateById(item);
    }

    @Override
    public void updateCartItem(Long userId, Long cartItemId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            removeCartItem(userId, cartItemId);
            return;
        }
        updateCartItemQuantity(userId, cartItemId, quantity);
    }

    @Override
    public List<CartItemResponse> getCartItems(Long userId) {
        Cart cart = getOrCreateCart(userId);
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId())
                .orderByDesc(CartItem::getCreatedAt);
        applyTenantFilter(wrapper);
        List<CartItem> items = cartItemMapper.selectList(wrapper);
        return items.stream().map(this::convertToCartItemResponse).collect(Collectors.toList());
    }

    @Override
    public List<CartResponse> getUserCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId())
                .orderByDesc(CartItem::getCreatedAt);
        applyTenantFilter(wrapper);
        List<CartItem> items = cartItemMapper.selectList(wrapper);
        return items.stream().map(item -> convertToCartResponse(item, cart.getId())).collect(Collectors.toList());
    }

    @Override
    public void clearCart(Long userId, List<Long> cartItemIds) {
        Cart cart = getOrCreateCart(userId);
        for (Long itemId : cartItemIds) {
            CartItem item = cartItemMapper.selectById(itemId);
            if (item != null && item.getCartId().equals(cart.getId())) {
                cartItemMapper.deleteById(itemId);
            }
        }
    }

    @Override
    public void clearCart(Long userId) {
        Cart cart = getOrCreateCart(userId);
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<CartItem>()
                .eq(CartItem::getCartId, cart.getId());
        applyTenantFilter(wrapper);
        cartItemMapper.delete(wrapper);
    }

    @Override
    public BigDecimal calculateCartTotal(Long userId, List<Long> cartItemIds) {
        if (cartItemIds == null || cartItemIds.isEmpty()) {
            return BigDecimal.ZERO;
        }
        Cart cart = getOrCreateCart(userId);
        BigDecimal total = BigDecimal.ZERO;
        for (Long itemId : cartItemIds) {
            CartItem item = cartItemMapper.selectById(itemId);
            if (item != null && item.getCartId().equals(cart.getId()) && item.getChecked() == 1) {
                ProductSku sku = productSkuMapper.selectById(item.getSkuId());
                if (sku != null) {
                    total = total.add(sku.getPrice().multiply(new BigDecimal(item.getQuantity())));
                }
            }
        }
        return total;
    }

    @Override
    public String calculateSelectedTotal(Long userId, List<Long> cartItemIds) {
        BigDecimal total = calculateCartTotal(userId, cartItemIds);
        return total.toPlainString();
    }

    @Override
    public void checkCartItem(Long userId, Long cartItemId, boolean checked) {
        Cart cart = getOrCreateCart(userId);
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null || !item.getCartId().equals(cart.getId())) {
            return;
        }
        item.setId(cartItemId);
        item.setChecked(checked ? 1 : 0);
        item.setUpdatedAt(LocalDateTime.now());
        cartItemMapper.updateById(item);
    }

    @Override
    public CartItemResponse getCartItem(Long cartItemId) {
        CartItem item = cartItemMapper.selectById(cartItemId);
        if (item == null) {
            return null;
        }
        return convertToCartItemResponse(item);
    }

    private Cart getOrCreateCart(Long userId) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        LambdaQueryWrapper<Cart> wrapper = new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId);
        if (tenantId != null) {
            wrapper.eq(Cart::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(Cart::getShopId, shopId);
        }
        Cart cart = cartMapper.selectOne(wrapper);
        if (cart == null) {
            cart = new Cart();
            cart.setTenantId(tenantId);
            cart.setShopId(shopId);
            cart.setUserId(userId);
            cart.setCreatedAt(LocalDateTime.now());
            cart.setUpdatedAt(LocalDateTime.now());
            cartMapper.insert(cart);
        }
        return cart;
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<CartItem> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(CartItem::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(CartItem::getShopId, shopId);
        }
    }

    private CartItemResponse convertToCartItemResponse(CartItem item) {
        CartItemResponse response = new CartItemResponse();
        response.setId(item.getId());
        response.setProductId(item.getProductId());
        response.setSkuId(item.getSkuId());
        response.setQuantity(item.getQuantity());
        response.setChecked(item.getChecked() == 1);

        Product product = productMapper.selectById(item.getProductId());
        ProductSku sku = productSkuMapper.selectById(item.getSkuId());

        if (product != null) {
            response.setProductName(product.getProductName());
            response.setProductImage(product.getMainImage());
        }
        if (sku != null) {
            response.setSkuName(sku.getSkuName());
            response.setUnitPrice(sku.getPrice());
            response.setTotalPrice(sku.getPrice().multiply(new BigDecimal(item.getQuantity())));
            response.setStockQuantity(sku.getStockQuantity());
        }
        return response;
    }

    private CartResponse convertToCartResponse(CartItem item, Long cartId) {
        CartResponse response = new CartResponse();
        response.setCartId(cartId);
        response.setCartItemId(item.getId());
        response.setProductId(item.getProductId());
        response.setSkuId(item.getSkuId());
        response.setQuantity(item.getQuantity());
        response.setChecked(item.getChecked() == 1);

        Product product = productMapper.selectById(item.getProductId());
        ProductSku sku = productSkuMapper.selectById(item.getSkuId());

        if (product != null) {
            response.setProductName(product.getProductName());
            response.setProductImage(product.getMainImage());
        }
        if (sku != null) {
            response.setSkuName(sku.getSkuName());
            response.setSkuSpecs(buildSkuSpecs(sku));
            response.setUnitPrice(sku.getPrice());
            response.setTotalPrice(sku.getPrice().multiply(new BigDecimal(item.getQuantity())));
            response.setStockQuantity(sku.getStockQuantity());
            response.setAvailable(sku.getStockQuantity() >= item.getQuantity());
            if (sku.getStockQuantity() < item.getQuantity()) {
                response.setUnavailableReason("库存不足");
            }
        }
        return response;
    }

    private String buildSkuSpecs(ProductSku sku) {
        StringBuilder sb = new StringBuilder();
        if (sku.getColor() != null) sb.append("颜色:").append(sku.getColor()).append(" ");
        if (sku.getSize() != null) sb.append("尺码:").append(sku.getSize()).append(" ");
        if (sku.getVersion() != null) sb.append("版本:").append(sku.getVersion()).append(" ");
        return sb.toString().trim();
    }
}
