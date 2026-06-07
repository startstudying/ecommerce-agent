package com.ecommerce.agent.commerce.order.api;

import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import java.util.List;

/**
 * Order draft API - cross-module contract for draft operations.
 */
public interface OrderDraftApi {
    OrderDraftResponse createOrderDraft(Long userId, CreateOrderDraftRequest request);
    OrderDraftResponse getOrderDraft(Long userId, Long draftId);
    List<OrderDraftResponse> getUserOrderDrafts(Long userId);
    boolean cancelOrderDraft(Long userId, Long draftId);
    boolean checkDraftOwner(Long draftId, Long userId);
    boolean validateDraft(Long draftId);
}
