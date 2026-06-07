package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.ai.gateway.prompt.entity.PromptTemplate;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 提示词模板 VO — 对外展示，隐藏内部字段
 */
@Data
public class PromptTemplateVO {

    private Long id;
    private String templateCode;
    private String templateName;
    private String description;
    private String category;
    private String variables;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static PromptTemplateVO from(PromptTemplate e) {
        PromptTemplateVO vo = new PromptTemplateVO();
        vo.setId(e.getId());
        vo.setTemplateCode(e.getTemplateCode());
        vo.setTemplateName(e.getTemplateName());
        vo.setDescription(e.getDescription());
        vo.setCategory(e.getCategory());
        vo.setVariables(e.getVariables());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
