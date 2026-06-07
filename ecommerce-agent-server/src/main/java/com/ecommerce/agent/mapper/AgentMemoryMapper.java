package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.AgentMemory;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent记忆Mapper接口
 */
@Mapper
public interface AgentMemoryMapper extends BaseMapper<AgentMemory> {
}
