package com.ecommerce.agent.rag.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("kb_index_task")
public class KbIndexTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id") private Long tenantId;
    @TableField("shop_id") private Long shopId;
    @TableField("doc_id") private Long docId;
    @TableField("task_type") private String taskType;
    @TableField("status") private String status;
    @TableField("retry_count") private Integer retryCount;
    @TableField("error_message") private String errorMessage;
    @TableField("started_at") private LocalDateTime startedAt;
    @TableField("finished_at") private LocalDateTime finishedAt;
    @TableField("created_at") private LocalDateTime createdAt;
    @TableField("updated_at") private LocalDateTime updatedAt;
}
