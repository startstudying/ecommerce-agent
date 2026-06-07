package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.CustomerServiceTicket;
import org.apache.ibatis.annotations.Mapper;

/**
 * 人工接管工单Mapper接口
 */
@Mapper
public interface CustomerServiceTicketMapper extends BaseMapper<CustomerServiceTicket> {
}
