package com.ecommerce.agent.a2a.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A2A 鉴权服务。
 * 根据 Bearer Token 解析出租户身份信息。
 * Token 从配置读取，支持多租户 Token 映射。
 */
@Slf4j
@Service
public class A2aAuthService {

    @Value("${a2a.enabled:true}")
    private boolean a2aEnabled;

    @Value("${a2a.api-token:}")
    private String defaultToken;

    /**
     * Token → A2aContext 映射表。
     * 生产环境应从数据库或配置中心读取，这里用内存 Map 简化。
     */
    private final Map<String, A2aContext> tokenContextMap = new ConcurrentHashMap<>();

    /**
     * 白名单 Skill ID。
     */
    private static final Set<String> ALLOWED_SKILLS = Set.of(
            "ecommerce.product_recommendation",
            "ecommerce.order_query",
            "ecommerce.logistics_query",
            "ecommerce.after_sale_consult",
            "ecommerce.knowledge_qa",
            "ecommerce.marketing_copy"
    );

    /**
     * 注册 Token 映射。
     */
    public void registerToken(String token, A2aContext context) {
        tokenContextMap.put(token, context);
    }

    /**
     * 验证 Token 并返回 A2A 上下文。
     *
     * @param token Bearer Token
     * @return A2aContext，验证失败返回 null
     */
    public A2aContext authenticate(String token) {
        if (!a2aEnabled) {
            log.warn("A2A is disabled");
            return null;
        }

        if (token == null || token.isBlank()) {
            return null;
        }

        // 先查注册表
        A2aContext ctx = tokenContextMap.get(token);
        if (ctx != null) {
            return ctx;
        }

        // 再查默认 Token
        if (!defaultToken.isBlank() && defaultToken.equals(token)) {
            A2aContext defaultCtx = new A2aContext();
            defaultCtx.setTenantId(1L);
            defaultCtx.setShopId(1L);
            defaultCtx.setUserId(0L);
            defaultCtx.setClientName("default-client");
            defaultCtx.setPermissions(Set.of("skill:execute"));
            return defaultCtx;
        }

        log.warn("A2A auth failed: invalid token");
        return null;
    }

    /**
     * 检查 SkillId 是否在白名单。
     */
    public boolean isSkillAllowed(String skillId) {
        return ALLOWED_SKILLS.contains(skillId);
    }

    /**
     * 获取所有白名单 Skill ID。
     */
    public Set<String> getAllowedSkills() {
        return ALLOWED_SKILLS;
    }
}
