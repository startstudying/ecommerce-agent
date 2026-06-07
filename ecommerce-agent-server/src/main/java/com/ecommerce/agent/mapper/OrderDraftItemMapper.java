package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.OrderDraftItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单草稿项Mapper接口
 */
@Mapper
public interface OrderDraftItemMapper extends BaseMapper<OrderDraftItem> {
}
