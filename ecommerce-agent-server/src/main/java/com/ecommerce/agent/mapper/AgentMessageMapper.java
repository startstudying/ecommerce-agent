package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.AgentMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * Agent消息Mapper接口
 */
@Mapper
public interface AgentMessageMapper extends BaseMapper<AgentMessage> {
}
