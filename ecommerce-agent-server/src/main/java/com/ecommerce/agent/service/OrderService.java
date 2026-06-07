package com.ecommerce.agent.service;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.commerce.order.api.OrderCommandApi;
import com.ecommerce.agent.commerce.order.api.OrderQueryApi;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;

/**
 * 订单服务接口
 */
public interface OrderService extends OrderQueryApi, OrderCommandApi {

    /**
     * 确认订单草稿，生成正式订单（需要二次确认）
     */
    ConfirmOrderResponse confirmOrderDraft(Long userId, Long draftId);

    /**
     * 订单详情
     */
    SalesOrderResponse getOrderDetail(Long userId, Long orderId);

    /**
     * 根据编号获取
     */
    SalesOrderResponse getOrderByNo(Long userId, String orderNo);
}
