package com.ecommerce.agent.skill.service.impl;

import com.ecommerce.agent.billing.service.UsageService;
import com.ecommerce.agent.skill.dto.SkillRunRequest;
import com.ecommerce.agent.skill.dto.SkillRunResponse;
import com.ecommerce.agent.skill.entity.AiSkillRunLog;
import com.ecommerce.agent.skill.handler.SkillHandler;
import com.ecommerce.agent.skill.service.SkillExecutorService;
import com.ecommerce.agent.skill.service.SkillLogService;
import com.ecommerce.agent.skill.service.SkillRegistryService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillExecutorServiceImpl implements SkillExecutorService {

    private final SkillRegistryService registryService;
    private final SkillLogService logService;
    private final UsageService usageService;

    @Override
    public SkillRunResponse executeSkill(String skillCode, SkillRunRequest request) {
        long startTime = System.currentTimeMillis();
        String requestId = generateRequestId();

        // 从 TenantContextHolder 获取租户上下文
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        Long userId = TenantContextHolder.getUserId();

        SkillHandler handler = registryService.getHandler(skillCode);
        if (handler == null) {
            String errorMsg = "Skill not found: " + skillCode;
            log.error(errorMsg);
            saveErrorLog(skillCode, requestId, request, errorMsg, startTime, tenantId, shopId, userId);
            return SkillRunResponse.error(skillCode, requestId, errorMsg);
        }

        try {
            SkillRunResponse response = handler.execute(request);
            saveSuccessLog(skillCode, requestId, request, response, startTime, tenantId, shopId, userId);

            // 记录 Token 消耗
            if (response.getInputTokens() != null || response.getOutputTokens() != null) {
                recordTokenUsage(tenantId, shopId, userId, skillCode, requestId, response);
            }

            return response;
        } catch (Exception e) {
            String errorMsg = e.getMessage();
            log.error("Skill execution failed: {}", skillCode, e);
            saveErrorLog(skillCode, requestId, request, errorMsg, startTime, tenantId, shopId, userId);
            return SkillRunResponse.error(skillCode, requestId, errorMsg);
        }
    }

    private String generateRequestId() {
        return java.util.UUID.randomUUID().toString().replace("-", "");
    }

    private void saveSuccessLog(String skillCode, String requestId, SkillRunRequest request,
                                SkillRunResponse response, long startTime,
                                Long tenantId, Long shopId, Long userId) {
        try {
            AiSkillRunLog log = new AiSkillRunLog();
            log.setTenantId(tenantId);
            log.setShopId(shopId);
            log.setCreatedBy(userId);
            log.setSkillCode(skillCode);
            log.setRequestId(requestId);
            log.setInputParams(request != null && request.getInputParams() != null
                    ? request.getInputParams().toString() : "");
            log.setOutputResult(response.getOutputResult());
            log.setStatus(1);
            log.setInputTokens(response.getInputTokens());
            log.setOutputTokens(response.getOutputTokens());
            log.setCostMs(System.currentTimeMillis() - startTime);
            log.setCreatedAt(LocalDateTime.now());
            logService.saveLog(log);
        } catch (Exception e) {
            log.error("Failed to save success log", e);
        }
    }

    private void saveErrorLog(String skillCode, String requestId, SkillRunRequest request,
                              String errorMsg, long startTime,
                              Long tenantId, Long shopId, Long userId) {
        try {
            AiSkillRunLog log = new AiSkillRunLog();
            log.setTenantId(tenantId);
            log.setShopId(shopId);
            log.setCreatedBy(userId);
            log.setSkillCode(skillCode);
            log.setRequestId(requestId);
            log.setInputParams(request != null && request.getInputParams() != null
                    ? request.getInputParams().toString() : "");
            log.setStatus(0);
            log.setErrorMessage(errorMsg);
            log.setCostMs(System.currentTimeMillis() - startTime);
            log.setCreatedAt(LocalDateTime.now());
            logService.saveLog(log);
        } catch (Exception e) {
            log.error("Failed to save error log", e);
        }
    }

    /**
     * 记录 Token 消耗：委托 UsageService 写入 usage_record 表（计费系统）
     */
    private void recordTokenUsage(Long tenantId, Long shopId, Long userId,
                                  String skillCode, String requestId, SkillRunResponse response) {
        try {
            if (tenantId == null) {
                return;
            }

            int inputTokens = response.getInputTokens() != null ? response.getInputTokens() : 0;
            int outputTokens = response.getOutputTokens() != null ? response.getOutputTokens() : 0;

            usageService.recordTokenUsage(tenantId, shopId, requestId, userId,
                    skillCode, inputTokens, outputTokens);

            log.debug("Recorded token usage for skill {}: input={}, output={}",
                    skillCode, inputTokens, outputTokens);
        } catch (Exception e) {
            // Token 记录失败不能影响主流程
            log.error("Failed to record token usage: {}", e.getMessage());
        }
    }
}
