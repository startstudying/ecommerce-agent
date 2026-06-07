package com.ecommerce.agent.rag.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.rag.entity.KnowledgeCategory;
import com.ecommerce.agent.rag.mapper.KnowledgeCategoryMapper;
import com.ecommerce.agent.rag.service.KnowledgeCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class KnowledgeCategoryServiceImpl implements KnowledgeCategoryService {

    private final KnowledgeCategoryMapper knowledgeCategoryMapper;

    @Override
    public Long findOrCreate(String categoryName, Long tenantId, Long shopId) {
        if (categoryName == null || categoryName.isBlank()) {
            return null;
        }
        String trimmed = categoryName.trim();

        // 查找已有分类
        LambdaQueryWrapper<KnowledgeCategory> qw = new LambdaQueryWrapper<>();
        qw.eq(KnowledgeCategory::getTenantId, tenantId)
          .eq(KnowledgeCategory::getShopId, shopId)
          .eq(KnowledgeCategory::getCategoryName, trimmed)
          .last("LIMIT 1");
        KnowledgeCategory existing = knowledgeCategoryMapper.selectOne(qw);
        if (existing != null) {
            return existing.getId();
        }

        // 自动创建分类
        KnowledgeCategory category = new KnowledgeCategory();
        category.setTenantId(tenantId);
        category.setShopId(shopId);
        category.setParentId(0L);
        category.setCategoryName(trimmed);
        category.setSortOrder(0);
        category.setStatus(1);
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        knowledgeCategoryMapper.insert(category);
        return category.getId();
    }

    @Override
    public KnowledgeCategory findById(Long id) {
        return knowledgeCategoryMapper.selectById(id);
    }
}
