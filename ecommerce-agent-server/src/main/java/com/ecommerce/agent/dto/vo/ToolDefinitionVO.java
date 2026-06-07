package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 工具定义 VO — 对外展示，隐藏内部字段
 */
@Data
public class ToolDefinitionVO {

    private Long id;
    private String toolCode;
    private String toolName;
    private String description;
    private String category;
    private String inputSchema;
    private String outputSchema;
    private String riskLevel;
    private Integer requiresConfirm;
    private Integer maxCallsPerMinute;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static ToolDefinitionVO from(ToolDefinition e) {
        ToolDefinitionVO vo = new ToolDefinitionVO();
        vo.setId(e.getId());
        vo.setToolCode(e.getToolCode());
        vo.setToolName(e.getToolName());
        vo.setDescription(e.getDescription());
        vo.setCategory(e.getCategory());
        vo.setInputSchema(e.getInputSchema());
        vo.setOutputSchema(e.getOutputSchema());
        vo.setRiskLevel(e.getRiskLevel());
        vo.setRequiresConfirm(e.getRequiresConfirm());
        vo.setMaxCallsPerMinute(e.getMaxCallsPerMinute());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
