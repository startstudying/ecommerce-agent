package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.AgentSession;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent会话Mapper接口
 */
@Mapper
public interface AgentSessionMapper extends BaseMapper<AgentSession> {
}
