package com.ecommerce.agent.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.workflow.entity.WorkflowRunLog;
import com.ecommerce.agent.workflow.mapper.WorkflowRunLogMapper;
import com.ecommerce.agent.workflow.service.WorkflowRunLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowRunLogServiceImpl implements WorkflowRunLogService {

    private final WorkflowRunLogMapper workflowRunLogMapper;

    @Override
    public Long saveRunLog(WorkflowRunLog log) {
        workflowRunLogMapper.insert(log);
        return log.getId();
    }

    @Override
    public void updateRunLogResult(Long id, String finalResult, boolean success, String errorMessage, Long costMs) {
        LambdaUpdateWrapper<WorkflowRunLog> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(WorkflowRunLog::getId, id)
                .set(WorkflowRunLog::getFinalResult, finalResult)
                .set(WorkflowRunLog::getSuccess, success ? 1 : 0)
                .set(WorkflowRunLog::getErrorMessage, errorMessage)
                .set(WorkflowRunLog::getTotalCostMs, costMs);
        workflowRunLogMapper.update(wrapper);
    }

    @Override
    public WorkflowRunLog getById(Long id) {
        return workflowRunLogMapper.selectById(id);
    }

    @Override
    public List<WorkflowRunLog> queryLogs(Long tenantId, Long sessionId, int page, int size) {
        LambdaQueryWrapper<WorkflowRunLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowRunLog::getTenantId, tenantId)
                .eq(WorkflowRunLog::getSessionId, sessionId)
                .orderByDesc(WorkflowRunLog::getCreatedAt);
        Page<WorkflowRunLog> pageParam = new Page<>(page, size);
        return workflowRunLogMapper.selectPage(pageParam, wrapper).getRecords();
    }
}
