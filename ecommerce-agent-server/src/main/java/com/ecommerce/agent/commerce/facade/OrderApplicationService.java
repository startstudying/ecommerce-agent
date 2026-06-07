package com.ecommerce.agent.commerce.facade;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.common.context.RequestContextHolder;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 订单应用服务 — AI Tool / Controller 统一入口
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderApplicationService {

    private final OrderService orderService;

    /**
     * 按订单号查询（租户校验）
     */
    public SalesOrderResponse getOrderDetail(Long orderId) {
        validateContext();
        return orderService.getOrderDetail(orderId);
    }

    /**
     * 按订单编号查询（租户校验）
     */
    public SalesOrderResponse getOrderByNo(String orderNo) {
        validateContext();
        return orderService.getOrderByNo(orderNo);
    }

    /**
     * 用户订单列表
     */
    public PageResult<SalesOrderResponse> getUserOrders(Long userId, String status, int page, int size) {
        validateContext();
        return orderService.getUserOrders(userId, status, page, size);
    }

    /**
     * 取消订单
     */
    public boolean cancelOrder(Long userId, Long orderId) {
        validateContext();
        return orderService.cancelOrder(userId, orderId);
    }

    private void validateContext() {
        Long tenantId = RequestContextHolder.getTenantId();
        Long shopId = RequestContextHolder.getShopId();
        if (tenantId == null || shopId == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "缺少租户上下文");
        }
    }
}
