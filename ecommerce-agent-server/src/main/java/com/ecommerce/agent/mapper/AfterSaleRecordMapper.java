package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.AfterSaleRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 售后记录Mapper接口
 */
@Mapper
public interface AfterSaleRecordMapper extends BaseMapper<AfterSaleRecord> {
}
