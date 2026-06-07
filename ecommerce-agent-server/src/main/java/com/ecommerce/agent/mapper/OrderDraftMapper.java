package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.OrderDraft;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单草稿Mapper接口
 */
@Mapper
public interface OrderDraftMapper extends BaseMapper<OrderDraft> {
}
