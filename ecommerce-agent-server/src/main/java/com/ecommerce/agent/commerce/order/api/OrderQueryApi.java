package com.ecommerce.agent.commerce.order.api;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import java.math.BigDecimal;

/**
 * Order query API - cross-module contract for order read operations.
 */
public interface OrderQueryApi {
    SalesOrderResponse getOrderDetail(Long orderId);
    SalesOrderResponse getOrderByNo(String orderNo);
    PageResult<SalesOrderResponse> getUserOrders(Long userId, String status, int page, int size);
    long getTodayOrderCount(Long tenantId, Long shopId);
    BigDecimal getTodaySalesAmount(Long tenantId, Long shopId);
    boolean checkOrderOwner(Long orderId, Long userId);
}
