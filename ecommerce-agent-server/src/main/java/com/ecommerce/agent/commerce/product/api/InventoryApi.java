package com.ecommerce.agent.commerce.product.api;

/**
 * Inventory API - cross-module contract for stock operations.
 * <p>
 * Other modules (e.g. order) should depend on this interface rather than
 * {@code InventoryService} to avoid tight coupling with the commerce module.
 */
public interface InventoryApi {

    /**
     * Get available stock quantity for a SKU.
     */
    int getAvailableStock(Long skuId);

    /**
     * Check whether sufficient stock is available.
     */
    boolean checkStock(Long skuId, int quantity);

    /**
     * Lock stock for an order (pre-order reservation).
     */
    boolean lockStock(Long skuId, int quantity, String orderNo);

    /**
     * Release previously locked stock (e.g. order cancelled).
     */
    boolean releaseStock(Long skuId, int quantity, String orderNo);

    /**
     * Deduct stock (called after order confirmation).
     */
    boolean deductStock(Long skuId, int quantity);

    /**
     * Increase stock (e.g. refund or cancellation).
     */
    boolean increaseStock(Long skuId, int quantity);
}
