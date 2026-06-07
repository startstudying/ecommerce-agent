package com.ecommerce.agent.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.CustomerSuccessRecord;
import com.ecommerce.agent.merchant.service.CustomerSuccessService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户成功 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/customer-success")
@RequiredArgsConstructor
public class CustomerSuccessController {

    private final CustomerSuccessService customerSuccessService;

    /**
     * 创建客户成功记录
     */
    @PostMapping
    public Result<CustomerSuccessRecord> createRecord(@RequestBody CustomerSuccessRecord record) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        if (record.getTenantId() == null) {
            return Result.fail("租户ID不能为空");
        }
        CustomerSuccessRecord created = customerSuccessService.createRecord(record);
        return Result.ok(created);
    }

    /**
     * 更新客户成功记录
     */
    @PutMapping("/{id}")
    public Result<CustomerSuccessRecord> updateRecord(
            @PathVariable Long id,
            @RequestBody CustomerSuccessRecord record) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        try {
            CustomerSuccessRecord updated = customerSuccessService.updateRecord(id, record);
            return Result.ok(updated);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取客户成功记录列表（分页）
     */
    @GetMapping
    public Result<Page<CustomerSuccessRecord>> getRecordList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer churnRisk,
            @RequestParam(required = false) Integer intentLevel) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        Page<CustomerSuccessRecord> result = customerSuccessService.getRecordList(page, size, churnRisk, intentLevel);
        return Result.ok(result);
    }

    /**
     * 获取待跟进记录
     */
    @GetMapping("/pending")
    public Result<List<CustomerSuccessRecord>> getPendingFollowUps(
            @RequestParam(defaultValue = "10") int limit) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        List<CustomerSuccessRecord> records = customerSuccessService.getPendingFollowUps(limit);
        return Result.ok(records);
    }

    /**
     * 根据租户ID获取记录
     */
    @GetMapping("/tenant/{tenantId}")
    public Result<CustomerSuccessRecord> getByTenantId(@PathVariable Long tenantId) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        CustomerSuccessRecord record = customerSuccessService.getByTenantId(tenantId);
        return Result.ok(record);
    }
}
