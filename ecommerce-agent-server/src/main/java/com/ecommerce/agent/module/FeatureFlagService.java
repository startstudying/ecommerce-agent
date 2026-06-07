package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 功能开关服务
 * <p>
 * 支持全局开关 + 租户级覆盖，Redis 缓存 60 秒。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FeatureFlagService {

    private final FeatureFlagMapper featureFlagMapper;
    private final FeatureFlagTenantOverrideMapper tenantOverrideMapper;
    private final StringRedisTemplate redisTemplate;

    private static final String FLAG_KEY_PREFIX = "module:flag:";
    private static final long CACHE_TTL_SECONDS = 60;

    /**
     * 判断功能开关是否启用（全局）
     */
    public boolean isEnabled(String flagKey) {
        String cacheKey = FLAG_KEY_PREFIX + flagKey;
        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            return "1".equals(cached);
        }

        FeatureFlag flag = featureFlagMapper.selectOne(
                new LambdaQueryWrapper<FeatureFlag>().eq(FeatureFlag::getFlagKey, flagKey)
        );
        boolean enabled = flag != null && Integer.valueOf(1).equals(flag.getEnabled());

        redisTemplate.opsForValue().set(cacheKey, enabled ? "1" : "0", CACHE_TTL_SECONDS, TimeUnit.SECONDS);
        return enabled;
    }

    /**
     * 判断功能开关是否启用（含租户级覆盖）
     */
    public boolean isEnabled(String flagKey, Long tenantId) {
        // 先查租户覆盖
        String tenantCacheKey = FLAG_KEY_PREFIX + flagKey + ":tenant:" + tenantId;
        String tenantCached = redisTemplate.opsForValue().get(tenantCacheKey);
        if (tenantCached != null) {
            return "1".equals(tenantCached);
        }

        FeatureFlagTenantOverride override = tenantOverrideMapper.selectOne(
                new LambdaQueryWrapper<FeatureFlagTenantOverride>()
                        .eq(FeatureFlagTenantOverride::getFlagKey, flagKey)
                        .eq(FeatureFlagTenantOverride::getTenantId, tenantId)
        );
        if (override != null) {
            boolean enabled = Integer.valueOf(1).equals(override.getEnabled());
            redisTemplate.opsForValue().set(tenantCacheKey, enabled ? "1" : "0", CACHE_TTL_SECONDS, TimeUnit.SECONDS);
            return enabled;
        }

        // 无覆盖，回退到全局
        return isEnabled(flagKey);
    }

    /**
     * 设置全局开关
     */
    public void setFlag(String flagKey, boolean enabled) {
        FeatureFlag flag = featureFlagMapper.selectOne(
                new LambdaQueryWrapper<FeatureFlag>().eq(FeatureFlag::getFlagKey, flagKey)
        );
        if (flag == null) {
            throw new IllegalArgumentException("功能开关不存在: " + flagKey);
        }
        flag.setEnabled(enabled ? 1 : 0);
        featureFlagMapper.updateById(flag);

        // 清除缓存
        redisTemplate.delete(FLAG_KEY_PREFIX + flagKey);
        log.info("Feature flag {} set to {}", flagKey, enabled);
    }

    /**
     * 列出所有开关
     */
    public List<FeatureFlag> listFlags() {
        return featureFlagMapper.selectList(
                new LambdaQueryWrapper<FeatureFlag>().orderByAsc(FeatureFlag::getId)
        );
    }
}
