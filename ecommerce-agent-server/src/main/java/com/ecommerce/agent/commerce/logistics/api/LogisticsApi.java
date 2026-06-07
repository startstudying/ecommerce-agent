package com.ecommerce.agent.commerce.logistics.api;

import com.ecommerce.agent.dto.response.LogisticsResponse;

/**
 * Logistics API - cross-module contract for logistics operations.
 */
public interface LogisticsApi {
    LogisticsResponse getLogisticsInfo(Long orderId);
    LogisticsResponse getLogisticsByTrackingNo(String companyCode, String trackingNo);
    boolean createLogistics(Long orderId, String companyCode, String trackingNo);
    LogisticsResponse mockCreateLogistics(Long orderId);
}
