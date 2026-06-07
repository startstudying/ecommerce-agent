package com.ecommerce.agent.workflow.service;

import com.ecommerce.agent.workflow.entity.WorkflowRunLog;

import java.util.List;

public interface WorkflowRunLogService {

    Long saveRunLog(WorkflowRunLog log);

    void updateRunLogResult(Long id, String finalResult, boolean success, String errorMessage, Long costMs);

    WorkflowRunLog getById(Long id);

    List<WorkflowRunLog> queryLogs(Long tenantId, Long sessionId, int page, int size);
}
