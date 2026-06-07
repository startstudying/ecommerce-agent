package com.ecommerce.agent.rag.service;

import com.ecommerce.agent.rag.entity.KnowledgeItem;

public interface KnowledgeItemService {

    /**
     * 保存知识条目
     */
    void save(KnowledgeItem item);
}
