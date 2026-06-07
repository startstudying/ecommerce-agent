package com.ecommerce.agent.commerce.aftersale.api;

import com.ecommerce.agent.dto.response.AfterSaleResponse;
import java.util.List;

/**
 * After-sale API - cross-module contract for after-sale operations.
 */
public interface AfterSaleApi {
    AfterSaleResponse applyRefund(Long userId, Long orderItemId, String reason);
    AfterSaleResponse applyReturnRefund(Long userId, Long orderItemId, String reason, String description);
    AfterSaleResponse applyExchange(Long userId, Long orderItemId, Long newSkuId, String reason);
    AfterSaleResponse getAfterSaleDetail(Long afterSaleId);
    List<AfterSaleResponse> getUserAfterSales(Long userId);
    boolean needManualReview(Long afterSaleId);
}
