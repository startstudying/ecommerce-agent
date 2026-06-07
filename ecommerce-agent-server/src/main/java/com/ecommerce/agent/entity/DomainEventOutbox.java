package com.ecommerce.agent.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 领域事件发件箱实体
 * 映射 domain_event_outbox 表
 */
@Data
@TableName("domain_event_outbox")
public class DomainEventOutbox {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("event_type")
    private String eventType;

    @TableField("aggregate_type")
    private String aggregateType;

    @TableField("aggregate_id")
    private String aggregateId;

    @TableField("payload")
    private String payload;

    /**
     * 0-待处理 1-已处理 2-失败(重试中) 3-死信(超出最大重试次数)
     */
    @TableField("status")
    private Integer status;

    @TableField("retry_count")
    private Integer retryCount;

    @TableField("max_retries")
    private Integer maxRetries;

    @TableField("tenant_id")
    private Long tenantId;

    @TableField("shop_id")
    private Long shopId;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("processed_at")
    private LocalDateTime processedAt;

    @TableField("error_message")
    private String errorMessage;

    @TableField("event_schema_version")
    private Integer eventSchemaVersion;

    @TableField("dead_letter_reason")
    private String deadLetterReason;

    @TableField("next_retry_at")
    private LocalDateTime nextRetryAt;
}
