package com.ecommerce.agent.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.dto.response.LogisticsResponse;
import com.ecommerce.agent.service.LogisticsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 物流控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
public class LogisticsController {

    private final LogisticsService logisticsService;

    /**
     * 查询订单物流信息
     */
    @GetMapping("/order/{orderId}")
    public Result<LogisticsResponse> getLogisticsInfo(@PathVariable Long orderId) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} query logistics for order {}", userId, orderId);
        LogisticsResponse response = logisticsService.getLogisticsInfo(orderId);
        return Result.ok(response);
    }

    /**
     * 根据快递单号查询物流
     */
    @GetMapping("/track")
    public Result<LogisticsResponse> getLogisticsByTrackingNo(
            @RequestParam String companyCode,
            @RequestParam String trackingNo) {
        Long userId = StpUtil.getLoginIdAsLong();
        log.info("User {} query logistics: {} {}", userId, companyCode, trackingNo);
        LogisticsResponse response = logisticsService.getLogisticsByTrackingNo(companyCode, trackingNo);
        return Result.ok(response);
    }
}
