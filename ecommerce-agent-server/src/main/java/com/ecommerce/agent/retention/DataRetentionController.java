package com.ecommerce.agent.retention;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.ecommerce.agent.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 数据保留策略管理 Controller
 * 所有端点需要平台管理员权限
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/retention")
@RequiredArgsConstructor
@SaCheckRole("admin")
public class DataRetentionController {

    private final DataRetentionService dataRetentionService;

    /**
     * 获取所有保留策略
     */
    @GetMapping("/policies")
    public Result<List<DataRetentionPolicy>> listPolicies() {
        return Result.ok(dataRetentionService.listPolicies());
    }

    /**
     * 更新指定表的保留策略
     */
    @PutMapping("/policies/{tableName}")
    public Result<Void> updatePolicy(@PathVariable String tableName,
                                     @RequestParam Integer retentionDays) {
        dataRetentionService.updatePolicy(tableName, retentionDays);
        return Result.ok(null);
    }

    /**
     * 触发指定表的数据清理
     */
    @PostMapping("/execute/{tableName}")
    public Result<Map<String, Object>> execute(@PathVariable String tableName) {
        Map<String, Object> result = dataRetentionService.cleanup(tableName);
        return Result.ok(result);
    }

    /**
     * 预估指定表的影响（不实际删除）
     */
    @PostMapping("/dry-run/{tableName}")
    public Result<Map<String, Object>> dryRun(@PathVariable String tableName) {
        Map<String, Object> result = dataRetentionService.dryRun(tableName);
        return Result.ok(result);
    }

    /**
     * 触发所有启用策略的数据清理
     */
    @PostMapping("/execute-all")
    public Result<List<Map<String, Object>>> executeAll() {
        List<Map<String, Object>> results = dataRetentionService.cleanupAll();
        return Result.ok(results);
    }

    /**
     * 预估所有策略的影响（不实际删除）
     */
    @PostMapping("/dry-run-all")
    public Result<List<Map<String, Object>>> dryRunAll() {
        List<Map<String, Object>> results = dataRetentionService.dryRunAll();
        return Result.ok(results);
    }
}
