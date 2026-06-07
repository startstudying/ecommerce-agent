package com.ecommerce.agent.rag.dto;

import lombok.Data;

@Data
public class DocumentResponse {
    private Long id;
    private String docName;
    private String fileType;
    private Long fileSize;
    private String status;
    private Integer chunkCount;
    private String createdAt;
}
