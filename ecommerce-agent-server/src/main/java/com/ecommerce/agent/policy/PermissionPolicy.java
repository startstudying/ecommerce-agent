package com.ecommerce.agent.policy;

import com.ecommerce.agent.security.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

/**
 * 权限策略
 * 检查 action 是否在用户角色权限范围内
 */
@Slf4j
@Component
public class PermissionPolicy implements Policy {

    /** 策略名称 */
    private static final String POLICY_NAME = "PermissionPolicy";

    /** action 到所需权限的映射 */
    private static final Map<String, String> ACTION_PERMISSION_MAP = Map.ofEntries(
            Map.entry("ai_chat", "agent:chat"),
            Map.entry("tool_call", "agent:tool"),
            Map.entry("command", "agent:command"),
            Map.entry("product_create", "product:create"),
            Map.entry("product_update", "product:update"),
            Map.entry("product_delete", "product:delete"),
            Map.entry("order_create", "order:create"),
            Map.entry("order_cancel", "order:cancel"),
            Map.entry("order_query", "order:query"),
            Map.entry("after_sale_apply", "after_sale:apply"),
            Map.entry("after_sale_approve", "after_sale:approve"),
            Map.entry("payment_process", "payment:process"),
            Map.entry("knowledge_manage", "knowledge:manage"),
            Map.entry("agent_config", "agent:config"),
            Map.entry("workflow_manage", "workflow:manage"),
            Map.entry("user_manage", "user:manage")
    );

    /** 平台管理员豁免的 action 集合 */
    private static final Set<String> ADMIN_EXEMPT_ACTIONS = Set.of(
            "ai_chat", "tool_call", "command", "order_query"
    );

    @Override
    public String getName() {
        return POLICY_NAME;
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public PolicyResult evaluate(PolicyContext context) {
        // 未登录用户拒绝
        if (context.getUserId() == null) {
            return PolicyResult.deny(POLICY_NAME, "用户未登录");
        }

        String action = context.getAction();
        if (action == null || action.isBlank()) {
            return PolicyResult.deny(POLICY_NAME, "操作类型不能为空");
        }

        // 平台管理员豁免部分检查
        UserContext userContext = buildUserContext(context);
        if (userContext.isAdmin() && ADMIN_EXEMPT_ACTIONS.contains(action)) {
            return PolicyResult.allow(POLICY_NAME);
        }

        // 检查 action 所需权限
        String requiredPermission = ACTION_PERMISSION_MAP.get(action);
        if (requiredPermission == null) {
            // 未定义权限映射的 action 默认允许
            log.debug("Action [{}] has no permission mapping, allowing by default", action);
            return PolicyResult.allow(POLICY_NAME);
        }

        if (!userContext.hasPermission(requiredPermission)) {
            log.warn("User [{}] lacks permission [{}] for action [{}]",
                    context.getUserId(), requiredPermission, action);
            return PolicyResult.deny(POLICY_NAME,
                    "权限不足，需要权限: " + requiredPermission);
        }

        return PolicyResult.allow(POLICY_NAME);
    }

    /**
     * 构建用户上下文
     */
    private UserContext buildUserContext(PolicyContext context) {
        UserContext userContext = new UserContext();
        userContext.setUserId(context.getUserId());
        // 从 TenantContextHolder 获取用户角色
        com.ecommerce.agent.tenant.context.TenantContext tenantCtx =
                com.ecommerce.agent.tenant.context.TenantContextHolder.getContext();
        if (tenantCtx != null) {
            userContext.setRole(tenantCtx.getUserRole());
        }
        return userContext;
    }
}
