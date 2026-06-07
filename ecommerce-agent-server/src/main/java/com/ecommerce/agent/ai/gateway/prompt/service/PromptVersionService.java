package com.ecommerce.agent.ai.gateway.prompt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptRelease;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptVersion;
import com.ecommerce.agent.ai.gateway.prompt.mapper.PromptReleaseMapper;
import com.ecommerce.agent.ai.gateway.prompt.mapper.PromptVersionMapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Prompt version management service.
 * Handles version listing, rollback, active version retrieval, and change auditing.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptVersionService {

    private final PromptVersionMapper versionMapper;
    private final PromptReleaseMapper releaseMapper;
    private final PromptAuditService promptAuditService;

    /**
     * List all versions of a template, ordered by version number descending.
     *
     * @param tenantId   tenant ID
     * @param templateId template ID
     * @return list of versions
     */
    public List<PromptVersion> getVersions(Long tenantId, Long templateId) {
        return versionMapper.selectList(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getTemplateId, templateId)
                        .orderByDesc(PromptVersion::getVersion)
        );
    }

    /**
     * Get the current active version of a template.
     *
     * @param tenantId   tenant ID
     * @param templateId template ID
     * @return active version, or null if none
     */
    public PromptVersion getActiveVersion(Long tenantId, Long templateId) {
        return versionMapper.selectOne(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getTemplateId, templateId)
                        .eq(PromptVersion::getStatus, "ACTIVE")
                        .last("LIMIT 1")
        );
    }

    /**
     * Rollback to a specific version.
     * Demotes the current ACTIVE version to DEPRECATED and promotes the target version to ACTIVE.
     * Records the rollback in both the release history and the audit log.
     *
     * @param tenantId   tenant ID
     * @param templateId template ID
     * @param versionId  target version ID to rollback to
     * @param userId     user performing the rollback
     */
    @Transactional(rollbackFor = Exception.class)
    public void rollback(Long tenantId, Long templateId, Long versionId, Long userId) {
        PromptVersion targetVersion = versionMapper.selectOne(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getId, versionId)
                        .last("LIMIT 1")
        );
        if (targetVersion == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "Version not found: " + versionId);
        }
        if (!templateId.equals(targetVersion.getTemplateId())) {
            throw new BusinessException(ErrorCode.PARAM_INVALID, "Version does not belong to the specified template");
        }

        // Demote current ACTIVE version
        PromptVersion currentActive = getActiveVersion(tenantId, templateId);
        String oldContent = null;
        if (currentActive != null) {
            oldContent = currentActive.getUserPromptTemplate();
            currentActive.setStatus("DEPRECATED");
            currentActive.setUpdatedAt(LocalDateTime.now());
            versionMapper.updateById(currentActive);
        }

        // Promote target version to ACTIVE
        String newContent = targetVersion.getUserPromptTemplate();
        targetVersion.setStatus("ACTIVE");
        targetVersion.setUpdatedAt(LocalDateTime.now());
        versionMapper.updateById(targetVersion);

        // Record release
        PromptRelease release = new PromptRelease();
        release.setTenantId(tenantId);
        release.setTemplateId(templateId);
        release.setVersionId(versionId);
        release.setVersion(targetVersion.getVersion());
        release.setReleasedBy(userId);
        release.setReleaseNote("Rollback to version " + targetVersion.getVersion());
        release.setCreatedAt(LocalDateTime.now());
        releaseMapper.insert(release);

        // Audit log
        promptAuditService.recordChange(tenantId, templateId, versionId,
                "ROLLBACK", oldContent, newContent, userId);

        log.info("Rolled back prompt: tenantId={}, templateId={}, to version={}",
                tenantId, templateId, targetVersion.getVersion());
    }

    /**
     * Record a prompt content change in the audit log.
     * Called when a new version is created or an existing version is edited.
     *
     * @param tenantId   tenant ID
     * @param templateId template ID
     * @param versionId  version ID (may be null for new versions)
     * @param oldContent previous prompt content
     * @param newContent new prompt content
     * @param userId     user making the change
     */
    public void recordChange(Long tenantId, Long templateId, Long versionId,
                             String oldContent, String newContent, Long userId) {
        promptAuditService.recordChange(tenantId, templateId, versionId,
                "UPDATE", oldContent, newContent, userId);
    }
}
