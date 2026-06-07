package com.ecommerce.agent.rag.dto;

import lombok.Data;

@Data
public class RagSearchRequest {
    private String query;
    private Long kbId;
    private Integer topK = 5;
}
