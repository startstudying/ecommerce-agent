package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.AgentToolLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent工具调用日志Mapper接口
 */
@Mapper
public interface AgentToolLogMapper extends BaseMapper<AgentToolLog> {
}
