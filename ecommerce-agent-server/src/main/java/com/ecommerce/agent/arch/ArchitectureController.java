package com.ecommerce.agent.arch;

import com.ecommerce.agent.common.Result;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 架构规则检查 API（仅平台管理员可访问）
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/architecture")
@RequiredArgsConstructor
public class ArchitectureController {

    private final ArchitectureRuleChecker architectureRuleChecker;

    /**
     * 运行架构规则检查
     *
     * @param rule 可选，指定规则名称；为空则运行所有规则
     * @return 检查报告
     */
    @GetMapping("/check")
    public Result<ArchitectureReport> check(
            @RequestParam(required = false) String rule) {
        if (!TenantContextHolder.isPlatformAdmin()) {
            return Result.error("无权限访问");
        }

        log.info("架构规则检查开始, rule={}", rule);

        ArchitectureReport report;
        if (rule != null && !rule.isBlank()) {
            report = architectureRuleChecker.checkRule(rule);
        } else {
            report = architectureRuleChecker.checkAll();
        }

        log.info("架构规则检查完成, 扫描{}个类, 发现{}个违规",
                report.getTotalClassesScanned(),
                report.getViolations().size());

        return Result.ok(report);
    }
}
