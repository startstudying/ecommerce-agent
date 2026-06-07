package com.ecommerce.agent.ai.gateway.prompt.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 提示词发布记录实体
 */
@Data
@TableName("prompt_release")
public class PromptRelease {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long tenantId;

    private Long templateId;

    private Long versionId;

    private Integer version;

    private Long releasedBy;

    private String releaseNote;

    private LocalDateTime createdAt;
}
