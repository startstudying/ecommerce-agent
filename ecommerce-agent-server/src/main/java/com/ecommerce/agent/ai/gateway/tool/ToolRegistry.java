package com.ecommerce.agent.ai.gateway.tool;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import com.ecommerce.agent.ai.gateway.tool.mapper.ToolDefinitionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 工具注册中心 - 管理工具定义的注册、查询和禁用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ToolRegistry {

    private final ToolDefinitionMapper toolDefinitionMapper;

    /**
     * 注册工具（保存或更新工具定义）
     */
    public void register(ToolDefinition tool) {
        Long tenantId = tool.getTenantId();
        String toolCode = tool.getToolCode();

        ToolDefinition existing = getByCode(tenantId, toolCode);
        if (existing != null) {
            tool.setId(existing.getId());
            tool.setUpdatedAt(LocalDateTime.now());
            toolDefinitionMapper.updateById(tool);
        } else {
            tool.setCreatedAt(LocalDateTime.now());
            tool.setUpdatedAt(LocalDateTime.now());
            try {
                toolDefinitionMapper.insert(tool);
            } catch (DuplicateKeyException e) {
                // 竞态条件：另一个线程在 select 和 insert 之间插入了相同记录
                existing = getByCode(tenantId, toolCode);
                if (existing != null) {
                    tool.setId(existing.getId());
                    tool.setUpdatedAt(LocalDateTime.now());
                    toolDefinitionMapper.updateById(tool);
                } else {
                    throw e;
                }
            }
        }
        log.info("Registered tool: tenant={}, code={}", tenantId, toolCode);
    }

    /**
     * 获取租户的所有活跃工具
     */
    public List<ToolDefinition> listActiveTools(Long tenantId) {
        return toolDefinitionMapper.selectList(
                new LambdaQueryWrapper<ToolDefinition>()
                        .eq(ToolDefinition::getTenantId, tenantId)
                        .eq(ToolDefinition::getStatus, "ACTIVE")
                        .orderByAsc(ToolDefinition::getToolCode)
        );
    }

    /**
     * 根据 toolCode 获取工具定义
     */
    public ToolDefinition getByCode(Long tenantId, String toolCode) {
        return toolDefinitionMapper.selectOne(
                new LambdaQueryWrapper<ToolDefinition>()
                        .eq(ToolDefinition::getTenantId, tenantId)
                        .eq(ToolDefinition::getToolCode, toolCode)
                        .last("LIMIT 1")
        );
    }

    /**
     * 根据分类获取工具列表
     */
    public List<ToolDefinition> listByCategory(Long tenantId, String category) {
        return toolDefinitionMapper.selectList(
                new LambdaQueryWrapper<ToolDefinition>()
                        .eq(ToolDefinition::getTenantId, tenantId)
                        .eq(ToolDefinition::getCategory, category)
                        .eq(ToolDefinition::getStatus, "ACTIVE")
                        .orderByAsc(ToolDefinition::getToolCode)
        );
    }

    /**
     * 禁用工具
     */
    public void disable(Long tenantId, String toolCode) {
        ToolDefinition tool = getByCode(tenantId, toolCode);
        if (tool != null) {
            tool.setStatus("DISABLED");
            tool.setUpdatedAt(LocalDateTime.now());
            toolDefinitionMapper.updateById(tool);
            log.info("Disabled tool: tenant={}, code={}", tenantId, toolCode);
        }
    }
}
