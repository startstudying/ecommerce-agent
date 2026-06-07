package com.ecommerce.agent.command;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.policy.PolicyDecision;
import com.ecommerce.agent.policy.PolicyEngine;
import com.ecommerce.agent.policy.PolicyResult;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.OperationLogService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 命令总线 - 分发命令到对应的处理器，提供幂等检查和审计日志
 */
@Slf4j
@Component
public class CommandBus {

    private final Map<String, CommandHandler<?, ?>> handlerMap = new ConcurrentHashMap<>();
    private final StringRedisTemplate redisTemplate;
    private final OperationLogService operationLogService;
    private final ObjectMapper objectMapper;
    private final PolicyEngine policyEngine;

    @Autowired
    public CommandBus(List<CommandHandler<?, ?>> handlers,
                      StringRedisTemplate redisTemplate,
                      OperationLogService operationLogService,
                      ObjectMapper objectMapper,
                      PolicyEngine policyEngine) {
        this.redisTemplate = redisTemplate;
        this.operationLogService = operationLogService;
        this.objectMapper = objectMapper;
        this.policyEngine = policyEngine;

        for (CommandHandler<?, ?> handler : handlers) {
            handlerMap.put(handler.getCommandType(), handler);
            log.info("Registered command handler: type={}, class={}",
                    handler.getCommandType(), handler.getClass().getSimpleName());
        }
    }

    /**
     * 分发命令到对应的处理器
     *
     * @param command 命令对象
     * @param <T>     命令类型
     * @param <R>     返回类型
     * @return 处理结果
     */
    @SuppressWarnings("unchecked")
    public <T extends Command<R>, R> R dispatch(T command) {
        String commandType = command.getCommandType();
        String idempotencyKey = command.getIdempotencyKey();

        // 1. 查找处理器
        CommandHandler<T, R> handler = (CommandHandler<T, R>) handlerMap.get(commandType);
        if (handler == null) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR, "未找到命令处理器: " + commandType);
        }

        // 2. PolicyEngine 策略检查
        PolicyResult policyResult = policyEngine.evaluate("command",
                Map.of("commandType", commandType));
        if (policyResult.getDecision() == PolicyDecision.DENY) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "策略拒绝: " + policyResult.getReason());
        }
        if (policyResult.getDecision() == PolicyDecision.LIMIT_EXCEEDED) {
            throw new BusinessException(ErrorCode.TRIAL_LIMIT_EXCEEDED, "额度超限: " + policyResult.getReason());
        }
        if (policyResult.getDecision() == PolicyDecision.REQUIRE_CONFIRMATION) {
            log.info("Command requires confirmation: type={}, reason={}", commandType, policyResult.getReason());
            // 下游可通过 command.isConfirmed() 检查
        }

        // 3. 幂等检查
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            String redisKey = "cmd:idempotent:" + idempotencyKey;
            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(redisKey, "1", 24, TimeUnit.HOURS);
            if (Boolean.FALSE.equals(acquired)) {
                log.warn("Duplicate command rejected: type={}, key={}", commandType, idempotencyKey);
                throw new BusinessException(ErrorCode.BUSINESS_ERROR, "请勿重复提交");
            }
        }

        // 3. 记录操作开始
        long startTime = System.currentTimeMillis();
        Long userId = UserContext.getCurrentUserId();
        String module = "command";

        try {
            // 4. 执行命令
            R result = handler.handle(command);

            // 5. 记录操作日志（成功）
            long elapsed = System.currentTimeMillis() - startTime;
            String detail = buildLogDetail(commandType, "SUCCESS", elapsed, null);
            operationLogService.log(module, commandType, detail);

            log.info("Command executed: type={}, user={}, elapsed={}ms", commandType, userId, elapsed);
            return result;

        } catch (Exception e) {
            // 6. 记录操作日志（失败）
            long elapsed = System.currentTimeMillis() - startTime;
            String detail = buildLogDetail(commandType, "FAILED", elapsed, e.getMessage());
            operationLogService.log(module, commandType, detail);

            log.error("Command failed: type={}, user={}, elapsed={}ms, error={}",
                    commandType, userId, elapsed, e.getMessage(), e);

            // 回滚幂等键（允许重试）
            if (idempotencyKey != null && !idempotencyKey.isBlank()) {
                redisTemplate.delete("cmd:idempotent:" + idempotencyKey);
            }

            throw e;
        }
    }

    private String buildLogDetail(String commandType, String status, long elapsed, String error) {
        try {
            return objectMapper.writeValueAsString(Map.of(
                    "commandType", commandType,
                    "status", status,
                    "elapsedMs", elapsed,
                    "tenantId", TenantContextHolder.getTenantId() != null ? TenantContextHolder.getTenantId() : 0,
                    "error", error != null ? error : ""
            ));
        } catch (Exception e) {
            return "{\"commandType\":\"" + commandType + "\",\"status\":\"" + status + "\"}";
        }
    }
}
