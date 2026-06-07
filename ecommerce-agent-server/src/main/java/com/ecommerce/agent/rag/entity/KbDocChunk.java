package com.ecommerce.agent.rag.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("kb_doc_chunk")
public class KbDocChunk {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id") private Long tenantId;
    @TableField("shop_id") private Long shopId;
    @TableField("kb_id") private Long kbId;
    @TableField("doc_id") private Long docId;
    @TableField("chunk_index") private Integer chunkIndex;
    @TableField("content") private String content;
    @TableField("content_hash") private String contentHash;
    @TableField("token_count") private Integer tokenCount;
    @TableField("page_no") private Integer pageNo;
    @TableField("section_title") private String sectionTitle;
    @TableField("vector_id") private String vectorId;
    @TableField("status") private String status;
    @TableField("created_at") private LocalDateTime createdAt;
    @TableField("updated_at") private LocalDateTime updatedAt;
}
