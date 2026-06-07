package com.ecommerce.agent.ai.gateway.tool.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.tool.entity.ToolDefinition;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工具定义 Mapper
 */
@Mapper
public interface ToolDefinitionMapper extends BaseMapper<ToolDefinition> {
}
