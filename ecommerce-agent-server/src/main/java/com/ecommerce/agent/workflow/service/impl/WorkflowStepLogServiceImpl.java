package com.ecommerce.agent.workflow.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.workflow.entity.WorkflowStepLog;
import com.ecommerce.agent.workflow.mapper.WorkflowStepLogMapper;
import com.ecommerce.agent.workflow.service.WorkflowStepLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkflowStepLogServiceImpl implements WorkflowStepLogService {

    private final WorkflowStepLogMapper workflowStepLogMapper;

    @Override
    public void saveStepLog(WorkflowStepLog stepLog) {
        workflowStepLogMapper.insert(stepLog);
    }

    @Override
    public List<WorkflowStepLog> getStepsByRunId(Long workflowRunId) {
        LambdaQueryWrapper<WorkflowStepLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkflowStepLog::getWorkflowRunId, workflowRunId)
                .orderByAsc(WorkflowStepLog::getStepIndex);
        return workflowStepLogMapper.selectList(wrapper);
    }
}
