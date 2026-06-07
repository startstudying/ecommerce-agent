package com.ecommerce.agent.commerce.product.api;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.dto.request.ProductSearchRequest;
import com.ecommerce.agent.dto.response.ProductResponse;
import com.ecommerce.agent.dto.response.ProductSkuResponse;
import com.ecommerce.agent.entity.Product;

import java.util.List;

/**
 * Product query API - cross-module contract for product read operations.
 * <p>
 * Other modules should depend on this interface rather than {@code ProductService}
 * to avoid tight coupling with the commerce module internals.
 */
public interface ProductQueryApi {

    /**
     * Search products with full request parameters.
     */
    PageResult<ProductResponse> searchProducts(ProductSearchRequest request);

    /**
     * Search products by keyword (convenience method).
     */
    PageResult<ProductResponse> searchProducts(String keyword, Integer page, Integer size);

    /**
     * Get product detail by id.
     */
    ProductResponse getProductDetail(Long productId);

    /**
     * Get all SKUs for a product.
     */
    List<ProductSkuResponse> getProductSkus(Long productId);

    /**
     * Get SKU detail by id.
     */
    ProductSkuResponse getSkuDetail(Long skuId);

    /**
     * Compare multiple products side by side.
     */
    List<ProductResponse> compareProducts(List<Long> productIds);

    /**
     * Get product recommendations for a user.
     */
    List<ProductResponse> recommendProducts(Long userId, int limit);

    /**
     * Check whether a product is currently on sale.
     */
    boolean checkProductOnSale(Long productId);

    /**
     * Get the raw product entity (for internal cross-module use).
     */
    Product getProductEntity(Long productId);
}
