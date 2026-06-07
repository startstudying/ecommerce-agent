package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.request.ApplyRefundRequest;
import com.ecommerce.agent.dto.request.ApplyReturnRefundRequest;
import com.ecommerce.agent.dto.request.ApplyExchangeRequest;
import com.ecommerce.agent.dto.response.AfterSaleResponse;
import com.ecommerce.agent.service.AfterSaleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 售后控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/aftersale")
@RequiredArgsConstructor
public class AfterSaleController {

    private final AfterSaleService afterSaleService;

    /**
     * 申请退款（未发货）
     */
    @PostMapping("/refund")
    public Result<AfterSaleResponse> applyRefund(@RequestBody ApplyRefundRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} apply refund for order item {}", userId, request.getOrderItemId());
        AfterSaleResponse response = afterSaleService.applyRefund(
                userId, request.getOrderItemId(), request.getReason());
        return Result.ok(response);
    }

    /**
     * 申请退货退款
     */
    @PostMapping("/return-refund")
    public Result<AfterSaleResponse> applyReturnRefund(@RequestBody ApplyReturnRefundRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} apply return refund for order item {}", userId, request.getOrderItemId());
        AfterSaleResponse response = afterSaleService.applyReturnRefund(
                userId, request.getOrderItemId(), request.getReason(), request.getDescription());
        return Result.ok(response);
    }

    /**
     * 申请换货
     */
    @PostMapping("/exchange")
    public Result<AfterSaleResponse> applyExchange(@RequestBody ApplyExchangeRequest request) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} apply exchange for order item {}, new sku: {}",
                userId, request.getOrderItemId(), request.getNewSkuId());
        AfterSaleResponse response = afterSaleService.applyExchange(
                userId, request.getOrderItemId(), request.getNewSkuId(), request.getReason());
        return Result.ok(response);
    }

    /**
     * 查询售后详情
     */
    @GetMapping("/{afterSaleId}")
    public Result<AfterSaleResponse> getAfterSaleDetail(@PathVariable Long afterSaleId) {
        Long userId = StpUtil.getLoginIdAsLong();
        AfterSaleResponse response = afterSaleService.getAfterSaleDetail(afterSaleId);
        return Result.ok(response);
    }

    /**
     * 用户售后列表
     */
    @GetMapping("/list")
    public Result<List<AfterSaleResponse>> getUserAfterSales() {
        Long userId = StpUtil.getLoginIdAsLong();
        List<AfterSaleResponse> responses = afterSaleService.getUserAfterSales(userId);
        return Result.ok(responses);
    }

    /**
     * 查询是否需要人工审核
     */
    @GetMapping("/{afterSaleId}/need-review")
    public Result<Boolean> needManualReview(@PathVariable Long afterSaleId) {
        boolean needReview = afterSaleService.needManualReview(afterSaleId);
        return Result.ok(needReview);
    }
}
