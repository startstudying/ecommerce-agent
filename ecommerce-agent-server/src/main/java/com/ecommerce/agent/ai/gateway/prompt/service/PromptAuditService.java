package com.ecommerce.agent.ai.gateway.prompt.service;

import com.ecommerce.agent.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * Prompt audit service.
 * Logs all prompt changes to the operation_log table for compliance and traceability.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptAuditService {

    private final OperationLogService operationLogService;

    /**
     * Record a prompt change in the audit log.
     *
     * @param tenantId   tenant ID
     * @param templateId template ID
     * @param versionId  version ID (may be null for new versions)
     * @param action     action type: UPDATE, ROLLBACK, CREATE, RELEASE
     * @param oldContent previous prompt content (may be null)
     * @param newContent new prompt content
     * @param userId     user performing the change
     */
    public void recordChange(Long tenantId, Long templateId, Long versionId,
                             String action, String oldContent, String newContent,
                             Long userId) {
        try {
            String detail = buildAuditDetail(templateId, versionId, action, oldContent, newContent);
            operationLogService.log("PROMPT", action, templateId, detail);
            log.debug("Recorded prompt audit: tenantId={}, templateId={}, action={}",
                    tenantId, templateId, action);
        } catch (Exception e) {
            log.error("Failed to record prompt audit: tenantId={}, templateId={}, action={}",
                    tenantId, templateId, action, e);
        }
    }

    private String buildAuditDetail(Long templateId, Long versionId, String action,
                                    String oldContent, String newContent) {
        StringBuilder sb = new StringBuilder();
        sb.append("templateId=").append(templateId);
        if (versionId != null) {
            sb.append(", versionId=").append(versionId);
        }
        sb.append(", action=").append(action);
        if (oldContent != null) {
            String truncated = oldContent.length() > 200
                    ? oldContent.substring(0, 200) + "..."
                    : oldContent;
            sb.append(", oldContent=").append(truncated);
        }
        if (newContent != null) {
            String truncated = newContent.length() > 200
                    ? newContent.substring(0, 200) + "..."
                    : newContent;
            sb.append(", newContent=").append(truncated);
        }
        return sb.toString();
    }
}
