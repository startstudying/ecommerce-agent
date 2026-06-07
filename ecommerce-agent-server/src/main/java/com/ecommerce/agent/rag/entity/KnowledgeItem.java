package com.ecommerce.agent.rag.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_item")
public class KnowledgeItem {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id") private Long tenantId;
    @TableField("shop_id") private Long shopId;
    @TableField("category_id") private Long categoryId;
    @TableField("item_type") private Integer itemType;
    @TableField("title") private String title;
    @TableField("question") private String question;
    @TableField("answer") private String answer;
    @TableField("keywords") private String keywords;
    @TableField("hit_count") private Integer hitCount;
    @TableField("priority") private Integer priority;
    @TableField("effective_time") private LocalDateTime effectiveTime;
    @TableField("expire_time") private LocalDateTime expireTime;
    @TableField("status") private Integer status;
    @TableField("created_by") private Long createdBy;
    @TableField("updated_by") private Long updatedBy;
    @TableField("created_at") private LocalDateTime createdAt;
    @TableField("updated_at") private LocalDateTime updatedAt;
    @TableLogic @TableField("deleted") private Integer deleted;
}
