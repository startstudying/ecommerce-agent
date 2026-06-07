package com.ecommerce.agent.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.SystemAlert;
import com.ecommerce.agent.service.SystemAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 系统告警管理
 */
@RestController
@RequestMapping("/api/system/alerts")
@RequiredArgsConstructor
public class SystemAlertController {

    private final SystemAlertService systemAlertService;

    /**
     * 查询告警列表
     */
    @GetMapping
    public Result<List<SystemAlert>> listAlerts(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String level) {
        return Result.success(systemAlertService.listAllAlerts(status, level));
    }

    /**
     * 查询活跃告警
     */
    @GetMapping("/active")
    public Result<List<SystemAlert>> listActiveAlerts() {
        return Result.success(systemAlertService.listActiveAlerts());
    }

    /**
     * 告警统计
     */
    @GetMapping("/stats")
    public Result<Map<String, Long>> alertStats() {
        long activeCount = systemAlertService.countActiveAlerts();
        return Result.success(Map.of("activeCount", activeCount));
    }

    /**
     * 处理告警
     */
    @PutMapping("/{id}/handle")
    public Result<Boolean> handleAlert(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String handledBy) {
        return Result.success(systemAlertService.handleAlert(id, status, handledBy));
    }
}
