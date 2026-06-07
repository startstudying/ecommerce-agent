package com.ecommerce.agent.service.impl;

import com.ecommerce.agent.entity.OperationLog;
import com.ecommerce.agent.mapper.OperationLogMapper;
import com.ecommerce.agent.service.OperationLogService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogMapper operationLogMapper;

    @Override
    public void log(String module, String action, String detail) {
        log(module, action, null, detail);
    }

    @Override
    public void log(String module, String action, Long targetId, String detail) {
        try {
            OperationLog operationLog = new OperationLog();
            operationLog.setUserId(TenantContextHolder.getUserId());
            operationLog.setOperationType(module + ":" + action);
            operationLog.setOperationContent(detail);
            if (targetId != null) {
                operationLog.setOperationParams("{\"targetId\":" + targetId + "}");
            }
            operationLog.setCreatedAt(LocalDateTime.now());
            operationLogMapper.insert(operationLog);
        } catch (Exception e) {
            log.error("记录操作日志失败: module={}, action={}, detail={}", module, action, detail, e);
        }
    }
}
