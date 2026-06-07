package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.ai.gateway.eval.entity.EvalDataset;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 评估数据集 VO — 对外展示，隐藏内部字段
 */
@Data
public class EvalDatasetVO {

    private Long id;
    private String datasetCode;
    private String datasetName;
    private String description;
    private String datasetType;
    private Integer sampleCount;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static EvalDatasetVO from(EvalDataset e) {
        EvalDatasetVO vo = new EvalDatasetVO();
        vo.setId(e.getId());
        vo.setDatasetCode(e.getDatasetCode());
        vo.setDatasetName(e.getDatasetName());
        vo.setDescription(e.getDescription());
        vo.setDatasetType(e.getDatasetType());
        vo.setSampleCount(e.getSampleCount());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
