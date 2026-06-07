package com.ecommerce.agent.rag.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("knowledge_category")
public class KnowledgeCategory {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id") private Long tenantId;
    @TableField("shop_id") private Long shopId;
    @TableField("parent_id") private Long parentId;
    @TableField("category_name") private String categoryName;
    @TableField("sort_order") private Integer sortOrder;
    @TableField("status") private Integer status;
    @TableField("created_at") private LocalDateTime createdAt;
    @TableField("updated_at") private LocalDateTime updatedAt;
}
