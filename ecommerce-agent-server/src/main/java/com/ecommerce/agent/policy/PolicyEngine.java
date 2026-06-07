package com.ecommerce.agent.policy;

import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统一策略引擎
 * 依次执行所有注册的策略，根据决策结果返回最终决定
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyEngine {

    private final List<Policy> policies;

    /**
     * 评估所有策略
     * 按 order 排序后依次执行，第一个 DENY/LIMIT_EXCEEDED 立即返回
     * 如果所有策略都 ALLOW，返回 ALLOW
     * 如果有 REQUIRE_CONFIRMATION/REQUIRE_HUMAN_REVIEW，返回该结果
     *
     * @param context 策略上下文
     * @return 最终策略结果
     */
    public PolicyResult evaluate(PolicyContext context) {
        List<Policy> sortedPolicies = policies.stream()
                .sorted((a, b) -> Integer.compare(a.getOrder(), b.getOrder()))
                .toList();

        PolicyResult lastNonAllowResult = null;

        for (Policy policy : sortedPolicies) {
            try {
                PolicyResult result = policy.evaluate(context);

                log.debug("Policy [{}] evaluated: decision={}, reason={}",
                        policy.getName(), result.getDecision(), result.getReason());

                // DENY 和 LIMIT_EXCEEDED 立即返回
                if (result.getDecision() == PolicyDecision.DENY
                        || result.getDecision() == PolicyDecision.LIMIT_EXCEEDED) {
                    log.info("Policy [{}] blocked action [{}]: decision={}, reason={}",
                            policy.getName(), context.getAction(),
                            result.getDecision(), result.getReason());
                    return result;
                }

                // 记录 REQUIRE_CONFIRMATION 和 REQUIRE_HUMAN_REVIEW
                if (result.getDecision() == PolicyDecision.REQUIRE_CONFIRMATION
                        || result.getDecision() == PolicyDecision.REQUIRE_HUMAN_REVIEW) {
                    lastNonAllowResult = result;
                }

            } catch (Exception e) {
                log.error("Policy [{}] evaluation failed: {}", policy.getName(), e.getMessage(), e);
                // 策略执行异常时拒绝操作
                return PolicyResult.deny(policy.getName(),
                        "策略执行异常: " + e.getMessage());
            }
        }

        // 如果有 REQUIRE_CONFIRMATION 或 REQUIRE_HUMAN_REVIEW，返回该结果
        if (lastNonAllowResult != null) {
            return lastNonAllowResult;
        }

        // 所有策略都 ALLOW
        return PolicyResult.allow("PolicyEngine");
    }

    /**
     * 评估策略（简化版）
     * 从 TenantContextHolder 和 UserContext 自动填充 tenantId/shopId/userId
     *
     * @param action 操作类型
     * @param params 额外参数
     * @return 最终策略结果
     */
    public PolicyResult evaluate(String action, Map<String, Object> params) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        Long userId = UserContext.getCurrentUserId();

        PolicyContext context = PolicyContext.builder()
                .tenantId(tenantId)
                .shopId(shopId)
                .userId(userId)
                .action(action)
                .params(params != null ? params : new HashMap<>())
                .build();

        return evaluate(context);
    }

    /**
     * 评估策略（简化版，无额外参数）
     *
     * @param action 操作类型
     * @return 最终策略结果
     */
    public PolicyResult evaluate(String action) {
        return evaluate(action, new HashMap<>());
    }
}
