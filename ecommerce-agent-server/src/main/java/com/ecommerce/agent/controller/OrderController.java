package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.common.idempotent.Idempotent;
import com.ecommerce.agent.dto.request.ConfirmOrderDraftRequest;
import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.service.OrderDraftService;
import com.ecommerce.agent.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderDraftService orderDraftService;
    private final OrderService orderService;

    /**
     * 创建订单草稿
     */
    @PostMapping("/draft")
    public Result<OrderDraftResponse> createOrderDraft(@RequestBody CreateOrderDraftRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} create order draft", userId);
        OrderDraftResponse response = orderDraftService.createOrderDraft(userId, request);
        return Result.ok(response);
    }

    /**
     * 查询订单草稿
     */
    @GetMapping("/draft/{draftId}")
    public Result<OrderDraftResponse> getOrderDraft(@PathVariable Long draftId) {
        Long userId = StpUtil.getLoginIdAsLong();
        OrderDraftResponse response = orderDraftService.getOrderDraft(userId, draftId);
        return Result.ok(response);
    }

    /**
     * 确认订单草稿（生成正式订单）
     */
    @Idempotent(expireSeconds = 30, message = "请勿重复提交订单")
    @PostMapping("/draft/{draftId}/confirm")
    public Result<ConfirmOrderResponse> confirmOrderDraft(
            @PathVariable Long draftId,
            @RequestBody ConfirmOrderDraftRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} confirm order draft: {}", userId, draftId);
        ConfirmOrderResponse response = orderService.confirmOrderDraft(userId, draftId);
        return Result.ok(response);
    }

    /**
     * 取消订单草稿
     */
    @PostMapping("/draft/{draftId}/cancel")
    public Result<Void> cancelOrderDraft(@PathVariable Long draftId) {
        Long userId = StpUtil.getLoginIdAsLong();
        orderDraftService.cancelOrderDraft(userId, draftId);
        return Result.ok();
    }

    /**
     * 获取订单详情
     */
    @GetMapping("/{orderId}")
    public Result<SalesOrderResponse> getOrderDetail(@PathVariable Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        SalesOrderResponse response = orderService.getOrderDetail(userId, orderId);
        return Result.ok(response);
    }

    /**
     * 用户订单列表
     */
    @GetMapping("/list")
    public Result<PageResult<SalesOrderResponse>> getUserOrders(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long userId = StpUtil.getLoginIdAsLong();
        PageResult<SalesOrderResponse> result = orderService.getUserOrders(userId, status, page, size);
        return Result.ok(result);
    }

    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    public Result<Void> cancelOrder(@PathVariable Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        orderService.cancelOrder(userId, orderId);
        return Result.ok();
    }
}
