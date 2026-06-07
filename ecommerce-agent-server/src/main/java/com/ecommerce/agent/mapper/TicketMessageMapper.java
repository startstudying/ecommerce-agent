package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.TicketMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 工单消息Mapper接口
 */
@Mapper
public interface TicketMessageMapper extends BaseMapper<TicketMessage> {
}
