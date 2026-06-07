package com.ecommerce.agent.ai.gateway.prompt.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptRelease;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptTemplate;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptVersion;
import com.ecommerce.agent.ai.gateway.prompt.service.PromptRenderService;
import com.ecommerce.agent.ai.gateway.prompt.service.PromptTemplateService;
import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 提示词中心 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/ai/prompts")
@RequiredArgsConstructor
public class PromptController {

    private final PromptTemplateService templateService;
    private final PromptRenderService renderService;

    /**
     * 获取模板列表
     */
    @GetMapping
    public Result<List<PromptTemplate>> list() {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(templateService.listActiveTemplates(tenantId));
    }

    /**
     * 保存模板
     */
    @PostMapping
    @SaCheckRole("merchant")
    public Result<Void> save(@RequestBody @Valid PromptTemplate template) {
        Long tenantId = TenantContextHolder.getTenantId();
        template.setTenantId(tenantId);
        templateService.saveTemplate(template);
        return Result.ok(null);
    }

    /**
     * 获取模板版本列表
     */
    @GetMapping("/{templateId}/versions")
    public Result<List<PromptVersion>> versions(@PathVariable Long templateId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(templateService.listVersions(tenantId, templateId));
    }

    /**
     * 保存新版本
     */
    @PostMapping("/{templateId}/versions")
    @SaCheckRole("merchant")
    public Result<PromptVersion> saveVersion(@PathVariable Long templateId,
                                             @RequestBody @Valid PromptVersion version) {
        Long tenantId = TenantContextHolder.getTenantId();
        PromptVersion saved = templateService.saveVersion(tenantId, templateId, version);
        return Result.ok(saved);
    }

    /**
     * 发布版本
     */
    @PostMapping("/{templateId}/versions/{versionId}/release")
    @SaCheckRole("merchant")
    public Result<Void> release(@PathVariable Long templateId,
                                @PathVariable Long versionId,
                                @RequestBody(required = false) Map<String, String> body) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long userId = StpUtil.getLoginIdAsLong();
        String releaseNote = body != null ? body.get("releaseNote") : null;
        templateService.releaseVersion(tenantId, templateId, versionId, userId, releaseNote);
        return Result.ok(null);
    }

    /**
     * 获取发布历史
     */
    @GetMapping("/{templateId}/releases")
    public Result<List<PromptRelease>> releases(@PathVariable Long templateId) {
        Long tenantId = TenantContextHolder.getTenantId();
        return Result.ok(templateService.listReleases(tenantId, templateId));
    }

    /**
     * 渲染预览
     */
    @PostMapping("/render")
    public Result<String> render(@RequestBody Map<String, Object> request) {
        Long tenantId = TenantContextHolder.getTenantId();
        String templateCode = (String) request.get("templateCode");
        @SuppressWarnings("unchecked")
        Map<String, String> variables = (Map<String, String>) request.get("variables");
        String rendered = renderService.render(tenantId, templateCode, variables);
        return Result.ok(rendered);
    }
}
