package com.ecommerce.agent.ai.gateway.prompt.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptRelease;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptTemplate;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptVersion;
import com.ecommerce.agent.ai.gateway.prompt.mapper.PromptReleaseMapper;
import com.ecommerce.agent.ai.gateway.prompt.mapper.PromptTemplateMapper;
import com.ecommerce.agent.ai.gateway.prompt.mapper.PromptVersionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 提示词模板服务
 * 负责模板、版本、发布记录的 CRUD 操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptTemplateService {

    private final PromptTemplateMapper templateMapper;
    private final PromptVersionMapper versionMapper;
    private final PromptReleaseMapper releaseMapper;

    /**
     * 获取租户的所有活跃模板
     */
    public List<PromptTemplate> listActiveTemplates(Long tenantId) {
        return templateMapper.selectList(
                new LambdaQueryWrapper<PromptTemplate>()
                        .eq(PromptTemplate::getTenantId, tenantId)
                        .eq(PromptTemplate::getStatus, "ACTIVE")
                        .orderByDesc(PromptTemplate::getUpdatedAt)
        );
    }

    /**
     * 根据 templateCode 获取模板
     */
    public PromptTemplate getByCode(Long tenantId, String templateCode) {
        return templateMapper.selectOne(
                new LambdaQueryWrapper<PromptTemplate>()
                        .eq(PromptTemplate::getTenantId, tenantId)
                        .eq(PromptTemplate::getTemplateCode, templateCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 保存/更新模板
     */
    public void saveTemplate(PromptTemplate template) {
        if (template.getId() == null) {
            template.setCreatedAt(LocalDateTime.now());
            template.setUpdatedAt(LocalDateTime.now());
            if (template.getStatus() == null) {
                template.setStatus("ACTIVE");
            }
            templateMapper.insert(template);
        } else {
            template.setUpdatedAt(LocalDateTime.now());
            templateMapper.updateById(template);
        }
    }

    /**
     * 获取模板的所有版本
     */
    public List<PromptVersion> listVersions(Long tenantId, Long templateId) {
        return versionMapper.selectList(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getTemplateId, templateId)
                        .orderByDesc(PromptVersion::getVersion)
        );
    }

    /**
     * 获取指定版本
     */
    public PromptVersion getVersion(Long tenantId, Long versionId) {
        return versionMapper.selectOne(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getId, versionId)
                        .last("LIMIT 1")
        );
    }

    /**
     * 获取模板的当前活跃版本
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
     * 保存新版本（自动递增版本号）
     */
    public PromptVersion saveVersion(Long tenantId, Long templateId, PromptVersion version) {
        // 查询当前最大版本号
        PromptVersion latest = versionMapper.selectOne(
                new LambdaQueryWrapper<PromptVersion>()
                        .eq(PromptVersion::getTenantId, tenantId)
                        .eq(PromptVersion::getTemplateId, templateId)
                        .orderByDesc(PromptVersion::getVersion)
                        .last("LIMIT 1")
        );

        int nextVersion = (latest != null) ? latest.getVersion() + 1 : 1;

        version.setTenantId(tenantId);
        version.setTemplateId(templateId);
        version.setVersion(nextVersion);
        if (version.getStatus() == null) {
            version.setStatus("DRAFT");
        }
        version.setCreatedAt(LocalDateTime.now());
        version.setUpdatedAt(LocalDateTime.now());
        versionMapper.insert(version);

        log.info("Saved prompt version: templateId={}, version={}", templateId, nextVersion);
        return version;
    }

    /**
     * 发布版本
     * 将旧 ACTIVE 版本改为 DEPRECATED，新版本改为 ACTIVE
     */
    @Transactional(rollbackFor = Exception.class)
    public void releaseVersion(Long tenantId, Long templateId, Long versionId, Long userId, String releaseNote) {
        // 1. 将当前 ACTIVE 版本改为 DEPRECATED
        PromptVersion currentActive = getActiveVersion(tenantId, templateId);
        if (currentActive != null) {
            currentActive.setStatus("DEPRECATED");
            currentActive.setUpdatedAt(LocalDateTime.now());
            versionMapper.updateById(currentActive);
        }

        // 2. 将目标版本改为 ACTIVE
        PromptVersion targetVersion = getVersion(tenantId, versionId);
        if (targetVersion == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "版本不存在: " + versionId);
        }
        targetVersion.setStatus("ACTIVE");
        targetVersion.setUpdatedAt(LocalDateTime.now());
        versionMapper.updateById(targetVersion);

        // 3. 记录发布历史
        PromptRelease release = new PromptRelease();
        release.setTenantId(tenantId);
        release.setTemplateId(templateId);
        release.setVersionId(versionId);
        release.setVersion(targetVersion.getVersion());
        release.setReleasedBy(userId);
        release.setReleaseNote(releaseNote);
        release.setCreatedAt(LocalDateTime.now());
        releaseMapper.insert(release);

        log.info("Released prompt version: templateId={}, versionId={}, version={}",
                templateId, versionId, targetVersion.getVersion());
    }

    /**
     * 获取发布历史
     */
    public List<PromptRelease> listReleases(Long tenantId, Long templateId) {
        return releaseMapper.selectList(
                new LambdaQueryWrapper<PromptRelease>()
                        .eq(PromptRelease::getTenantId, tenantId)
                        .eq(PromptRelease::getTemplateId, templateId)
                        .orderByDesc(PromptRelease::getCreatedAt)
        );
    }
}
