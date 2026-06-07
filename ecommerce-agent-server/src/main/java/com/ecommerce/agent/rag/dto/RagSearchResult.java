package com.ecommerce.agent.rag.dto;

import lombok.Data;

@Data
public class RagSearchResult {
    private String docName;
    private String chunkContent;
    private Float score;
    private Integer pageNo;
    private String sectionTitle;
}
