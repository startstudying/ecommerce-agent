package com.ecommerce.agent.ai.gateway.model.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelCallLog;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelConfig;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelRouteRule;
import com.ecommerce.agent.ai.gateway.model.mapper.AiModelCallLogMapper;
import com.ecommerce.agent.ai.gateway.model.mapper.AiModelConfigMapper;
import com.ecommerce.agent.ai.gateway.model.mapper.AiModelRouteRuleMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 模型配置服务
 * 负责模型配置、路由规则、调用日志的 CRUD 操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ModelConfigService {

    private final AiModelConfigMapper modelConfigMapper;
    private final AiModelRouteRuleMapper routeRuleMapper;
    private final AiModelCallLogMapper callLogMapper;

    /**
     * 获取租户的所有活跃模型配置，按 priority 升序排列
     */
    public List<AiModelConfig> listActiveModels(Long tenantId) {
        return modelConfigMapper.selectList(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getTenantId, tenantId)
                        .eq(AiModelConfig::getStatus, "ACTIVE")
                        .orderByAsc(AiModelConfig::getPriority)
        );
    }

    /**
     * 根据 modelCode 获取模型配置
     */
    public AiModelConfig getByCode(Long tenantId, String modelCode) {
        return modelConfigMapper.selectOne(
                new LambdaQueryWrapper<AiModelConfig>()
                        .eq(AiModelConfig::getTenantId, tenantId)
                        .eq(AiModelConfig::getModelCode, modelCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 保存/更新模型配置
     */
    public void saveConfig(AiModelConfig config) {
        if (config.getId() == null) {
            config.setCreatedAt(LocalDateTime.now());
            config.setUpdatedAt(LocalDateTime.now());
            modelConfigMapper.insert(config);
        } else {
            config.setUpdatedAt(LocalDateTime.now());
            modelConfigMapper.updateById(config);
        }
    }

    /**
     * 获取租户的所有路由规则
     */
    public List<AiModelRouteRule> listRouteRules(Long tenantId) {
        return routeRuleMapper.selectList(
                new LambdaQueryWrapper<AiModelRouteRule>()
                        .eq(AiModelRouteRule::getTenantId, tenantId)
                        .orderByAsc(AiModelRouteRule::getPriority)
        );
    }

    /**
     * 根据场景+渠道匹配路由规则，返回 modelCode。
     * 优先精确匹配（scene + channel），再匹配仅 scene 的规则。
     */
    public String resolveModelCode(Long tenantId, String scene, String channel) {
        // 1. 精确匹配：scene + channel
        AiModelRouteRule exactMatch = routeRuleMapper.selectOne(
                new LambdaQueryWrapper<AiModelRouteRule>()
                        .eq(AiModelRouteRule::getTenantId, tenantId)
                        .eq(AiModelRouteRule::getStatus, "ACTIVE")
                        .eq(AiModelRouteRule::getScene, scene)
                        .eq(AiModelRouteRule::getChannel, channel)
                        .orderByAsc(AiModelRouteRule::getPriority)
                        .last("LIMIT 1")
        );
        if (exactMatch != null) {
            return exactMatch.getModelCode();
        }

        // 2. 降级匹配：仅 scene
        AiModelRouteRule sceneMatch = routeRuleMapper.selectOne(
                new LambdaQueryWrapper<AiModelRouteRule>()
                        .eq(AiModelRouteRule::getTenantId, tenantId)
                        .eq(AiModelRouteRule::getStatus, "ACTIVE")
                        .eq(AiModelRouteRule::getScene, scene)
                        .orderByAsc(AiModelRouteRule::getPriority)
                        .last("LIMIT 1")
        );
        if (sceneMatch != null) {
            return sceneMatch.getModelCode();
        }

        return null;
    }

    /**
     * 记录调用日志
     */
    public void logCall(AiModelCallLog callLog) {
        if (callLog.getCreatedAt() == null) {
            callLog.setCreatedAt(LocalDateTime.now());
        }
        callLogMapper.insert(callLog);
    }

    /**
     * 查询调用日志（分页）
     */
    public IPage<AiModelCallLog> listCallLogs(Long tenantId, String modelCode, int page, int size) {
        LambdaQueryWrapper<AiModelCallLog> wrapper = new LambdaQueryWrapper<AiModelCallLog>()
                .eq(AiModelCallLog::getTenantId, tenantId)
                .orderByDesc(AiModelCallLog::getCreatedAt);
        if (modelCode != null && !modelCode.isEmpty()) {
            wrapper.eq(AiModelCallLog::getModelCode, modelCode);
        }
        return callLogMapper.selectPage(new Page<>(page, size), wrapper);
    }
}
