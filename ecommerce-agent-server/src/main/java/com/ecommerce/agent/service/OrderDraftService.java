package com.ecommerce.agent.service;

import com.ecommerce.agent.commerce.order.api.OrderDraftApi;
import com.ecommerce.agent.dto.response.OrderDraftResponse;

/**
 * 订单草稿服务接口
 */
public interface OrderDraftService extends OrderDraftApi {

    /**
     * 根据编号获取
     */
    OrderDraftResponse getOrderDraftByNo(Long userId, String draftNo);

    /**
     * 过期处理（定时任务调用）
     */
    void expireOrderDrafts();
}
