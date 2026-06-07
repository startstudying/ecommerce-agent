package com.ecommerce.agent.rag.service;

import com.ecommerce.agent.rag.entity.KnowledgeCategory;

public interface KnowledgeCategoryService {

    /**
     * 按名称查找分类，不存在则自动创建
     */
    Long findOrCreate(String categoryName, Long tenantId, Long shopId);

    /**
     * 按 ID 查找分类
     */
    KnowledgeCategory findById(Long id);
}
