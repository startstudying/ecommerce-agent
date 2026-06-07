package com.ecommerce.agent.rag.dto;

import lombok.Data;

@Data
public class DocumentUploadRequest {
    private Long kbId;
    // file is handled by MultipartFile in controller
}
