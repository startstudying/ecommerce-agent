package com.ecommerce.agent.policy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * 命令访问控制策略
 * 检查 command type 风险等级
 */
@Slf4j
@Component
public class CommandPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "CommandPolicy";

    /** 需要二次确认的高风险命令 */
    private static final Set<String> HIGH_RISK_COMMANDS = Set.of(
            "confirm_order", "mock_pay", "apply_after_sale",
            "cancel_order", "refund_process", "delete_product",
            "batch_update_price", "batch_update_stock"
    );

    /** 需要人工审核的极高风险命令 */
    private static final Set<String> CRITICAL_COMMANDS = Set.of(
            "force_close_order", "manual_refund", "reset_user_password",
            "delete_tenant_data"
    );

    /** 命令风险等级映射 */
    private static final Map<String, String> COMMAND_RISK_MAP = Map.ofEntries(
            Map.entry("confirm_order", "HIGH"),
            Map.entry("mock_pay", "HIGH"),
            Map.entry("apply_after_sale", "HIGH"),
            Map.entry("cancel_order", "HIGH"),
            Map.entry("refund_process", "HIGH"),
            Map.entry("delete_product", "HIGH"),
            Map.entry("batch_update_price", "HIGH"),
            Map.entry("batch_update_stock", "HIGH"),
            Map.entry("force_close_order", "CRITICAL"),
            Map.entry("manual_refund", "CRITICAL"),
            Map.entry("reset_user_password", "CRITICAL"),
            Map.entry("delete_tenant_data", "CRITICAL")
    );

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 60;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        // 只检查 command 类型的操作
        if (!"command".equals(context.getAction())) {
            return PolicyResult.allow(POLICY_NAME);
        }

        String commandType = context.getStringParam("commandType");
        if (commandType == null || commandType.isBlank()) {
            return PolicyResult.deny(POLICY_NAME, "命令类型不能为空");
        }

        // 检查极高风险命令
        if (CRITICAL_COMMANDS.contains(commandType)) {
            log.warn("CRITICAL command detected: user={}, command={}", context.getUserId(), commandType);
            return PolicyResult.requireHumanReview(POLICY_NAME,
                    "极高风险命令需要人工审核: " + commandType)
                    .withContext("commandType", commandType)
                    .withContext("riskLevel", "CRITICAL");
        }

        // 检查高风险命令
        if (HIGH_RISK_COMMANDS.contains(commandType)) {
            log.warn("HIGH risk command detected: user={}, command={}", context.getUserId(), commandType);
            return PolicyResult.requireConfirmation(POLICY_NAME,
                    "高风险命令需要二次确认: " + commandType)
                    .withContext("commandType", commandType)
                    .withContext("riskLevel", "HIGH");
        }

        return PolicyResult.allow(POLICY_NAME);
    }
}
