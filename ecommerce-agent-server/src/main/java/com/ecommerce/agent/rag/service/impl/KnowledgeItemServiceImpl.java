package com.ecommerce.agent.rag.service.impl;

import com.ecommerce.agent.rag.entity.KnowledgeItem;
import com.ecommerce.agent.rag.mapper.KnowledgeItemMapper;
import com.ecommerce.agent.rag.service.KnowledgeItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KnowledgeItemServiceImpl implements KnowledgeItemService {

    private final KnowledgeItemMapper knowledgeItemMapper;

    @Override
    public void save(KnowledgeItem item) {
        knowledgeItemMapper.insert(item);
    }
}
