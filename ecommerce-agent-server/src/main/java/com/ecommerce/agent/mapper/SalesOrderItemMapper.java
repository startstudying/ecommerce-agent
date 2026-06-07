package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.SalesOrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售订单项Mapper接口
 */
@Mapper
public interface SalesOrderItemMapper extends BaseMapper<SalesOrderItem> {
}
