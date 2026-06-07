package com.ecommerce.agent.merchant.controller;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.entity.IndustryTemplate;
import com.ecommerce.agent.merchant.service.IndustryTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 行业模板 Controller
 */
@Slf4j
@RestController
@RequestMapping("/api/industry-templates")
@RequiredArgsConstructor
public class IndustryTemplateController {

    private final IndustryTemplateService industryTemplateService;

    /**
     * 获取所有活跃的行业模板
     */
    @GetMapping
    public Result<List<IndustryTemplate>> listTemplates() {
        List<IndustryTemplate> templates = industryTemplateService.listActiveTemplates();
        return Result.ok(templates);
    }

    /**
     * 根据行业编码获取模板
     */
    @GetMapping("/{industryCode}")
    public Result<IndustryTemplate> getByCode(@PathVariable String industryCode) {
        IndustryTemplate template = industryTemplateService.getByCode(industryCode);
        if (template == null) {
            return Result.fail("行业模板不存在: " + industryCode);
        }
        return Result.ok(template);
    }

    /**
     * 一键应用模板
     */
    @PostMapping("/{industryCode}/apply")
    public Result<IndustryTemplate> applyTemplate(@PathVariable String industryCode) {
        try {
            IndustryTemplate template = industryTemplateService.applyTemplate(industryCode);
            return Result.ok(template);
        } catch (IllegalArgumentException e) {
            return Result.fail(e.getMessage());
        }
    }
}
