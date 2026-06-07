package com.ecommerce.agent.tenant.controller;

import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.ecommerce.agent.tenant.entity.Tenant;
import com.ecommerce.agent.tenant.service.TenantService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 租户/试用 Controller
 */
@RestController
@RequestMapping("/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    /**
     * 创建试用商户
     */
    @PostMapping("/trial")
    public Result<Map<String, Object>> createTrialTenant(@RequestBody CreateTrialRequest request) {
        if (request.getTenantName() == null || request.getTenantName().isBlank()) {
            return Result.error(ErrorCode.PARAM_EMPTY, "商户名称不能为空");
        }
        if (request.getContactName() == null || request.getContactName().isBlank()) {
            return Result.error(ErrorCode.PARAM_EMPTY, "联系人不能为空");
        }
        if (request.getContactPhone() == null || request.getContactPhone().isBlank()) {
            return Result.error(ErrorCode.PARAM_EMPTY, "联系电话不能为空");
        }

        Tenant tenant = tenantService.createTrialTenant(
                request.getTenantName(),
                request.getContactName(),
                request.getContactPhone(),
                request.getContactEmail()
        );

        Map<String, Object> detail = tenantService.getTrialStatusDetail(tenant.getId());
        detail.put("tenantId", tenant.getId());
        detail.put("tenantCode", tenant.getTenantCode());
        detail.put("tenantName", tenant.getTenantName());
        return Result.ok(detail);
    }

    /**
     * 获取试用状态（从登录态获取 tenantId，禁止前端传入）
     */
    @GetMapping("/trial/status")
    public Result<Map<String, Object>> getTrialStatus() {
        Long tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return Result.error(ErrorCode.UNAUTHORIZED, "未登录");
        }
        Map<String, Object> detail = tenantService.getTrialStatusDetail(tenantId);
        return Result.ok(detail);
    }

    /**
     * 创建试用请求体
     */
    @Data
    public static class CreateTrialRequest {
        private String tenantName;
        private String contactName;
        private String contactPhone;
        private String contactEmail;
    }
}
