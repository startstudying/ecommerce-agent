package com.ecommerce.agent.merchant.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.LeadForm;
import com.ecommerce.agent.merchant.dto.ConvertLeadRequest;
import com.ecommerce.agent.merchant.dto.LeadFormRequest;
import com.ecommerce.agent.merchant.service.LeadFormService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 销售线索 Controller
 */
@Slf4j
@RestController
@RequiredArgsConstructor
public class LeadFormController {

    private final LeadFormService leadFormService;

    /**
     * 提交销售线索（公开接口，试用申请页面使用）
     */
    @PostMapping("/leads")
    public Result<LeadForm> submitLead(@RequestBody LeadFormRequest request) {
        try {
            LeadForm lead = leadFormService.submitLead(request);
            return Result.ok(lead);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 获取线索列表（管理员接口）
     */
    @GetMapping("/api/admin/leads")
    public Result<Page<LeadForm>> getLeadList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer status) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        Page<LeadForm> result = leadFormService.getLeadList(page, size, status);
        return Result.ok(result);
    }

    /**
     * 更新线索状态（管理员接口）
     */
    @PutMapping("/api/admin/leads/{id}/status")
    public Result<Void> updateLeadStatus(
            @PathVariable Long id,
            @RequestBody Map<String, Integer> body) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        Integer status = body.get("status");
        if (status == null) {
            return Result.fail("状态不能为空");
        }
        try {
            leadFormService.updateLeadStatus(id, status);
            return Result.ok();
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }

    /**
     * 线索转试用（管理员接口）
     */
    @PostMapping("/api/admin/leads/{id}/convert")
    public Result<LeadForm> convertLead(
            @PathVariable Long id,
            @RequestBody(required = false) ConvertLeadRequest request) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }
        try {
            LeadForm lead = leadFormService.convertLead(id, request);
            return Result.ok(lead);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
