package com.ecommerce.agent.workflow.service;

import com.ecommerce.agent.workflow.entity.WorkflowStepLog;

import java.util.List;

public interface WorkflowStepLogService {

    void saveStepLog(WorkflowStepLog stepLog);

    List<WorkflowStepLog> getStepsByRunId(Long workflowRunId);
}
