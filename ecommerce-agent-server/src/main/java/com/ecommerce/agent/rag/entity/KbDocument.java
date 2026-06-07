package com.ecommerce.agent.rag.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("kb_document")
public class KbDocument {
    @TableId(type = IdType.AUTO)
    private Long id;
    @TableField("tenant_id") private Long tenantId;
    @TableField("shop_id") private Long shopId;
    @TableField("kb_id") private Long kbId;
    @TableField("doc_name") private String docName;
    @TableField("file_type") private String fileType;
    @TableField("file_size") private Long fileSize;
    @TableField("storage_path") private String storagePath;
    @TableField("status") private String status;
    @TableField("version") private Integer version;
    @TableField("chunk_count") private Integer chunkCount;
    @TableField("error_message") private String errorMessage;
    @TableField("uploaded_by") private Long uploadedBy;
    @TableField("created_at") private LocalDateTime createdAt;
    @TableField("updated_at") private LocalDateTime updatedAt;
}
