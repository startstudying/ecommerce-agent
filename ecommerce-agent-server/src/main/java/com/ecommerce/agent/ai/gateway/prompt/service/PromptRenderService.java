package com.ecommerce.agent.ai.gateway.prompt.service;

import com.ecommerce.agent.ai.gateway.prompt.entity.PromptTemplate;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptVersion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;

import java.util.Map;

/**
 * 提示词渲染服务
 * 将 {{variable}} 占位符替换为实际值
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PromptRenderService {

    private final PromptTemplateService templateService;

    /**
     * 渲染提示词模板（使用当前活跃版本）。
     *
     * @param tenantId     租户 ID
     * @param templateCode 模板编码
     * @param variables    变量值 Map
     * @return 渲染后的用户提示词
     */
    public String render(Long tenantId, String templateCode, Map<String, String> variables) {
        PromptTemplate template = templateService.getByCode(tenantId, templateCode);
        if (template == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "模板不存在: " + templateCode);
        }

        PromptVersion activeVersion = templateService.getActiveVersion(tenantId, template.getId());
        if (activeVersion == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "模板无活跃版本: " + templateCode);
        }

        return doRender(activeVersion.getUserPromptTemplate(), variables);
    }

    /**
     * 渲染指定版本的提示词。
     *
     * @param tenantId  租户 ID
     * @param versionId 版本 ID
     * @param variables 变量值 Map
     * @return 渲染后的用户提示词
     */
    public String renderVersion(Long tenantId, Long versionId, Map<String, String> variables) {
        PromptVersion version = templateService.getVersion(tenantId, versionId);
        if (version == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "版本不存在: " + versionId);
        }
        return doRender(version.getUserPromptTemplate(), variables);
    }

    /**
     * 执行实际的变量替换。
     * 支持 {{variable}} 格式。
     */
    private String doRender(String template, Map<String, String> variables) {
        if (template == null || variables == null) {
            return template;
        }

        // 校验变量值：白名单长度限制，防止模板注入
        final int maxValueLength = 10000;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String value = entry.getValue();
            if (value != null && value.length() > maxValueLength) {
                throw new BusinessException(ErrorCode.PARAM_INVALID,
                        "变量值过长: " + entry.getKey() + "，最大允许 " + maxValueLength + " 字符");
            }
        }

        String result = template;
        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String value = entry.getValue();
            if (value != null) {
                // 转义变量值中的模板定界符，防止二次渲染注入
                value = value.replace("{{", "\\{\\{").replace("}}", "\\}\\}");
            }
            result = result.replace("{{" + entry.getKey() + "}}",
                    value != null ? value : "");
        }
        return result;
    }
}
