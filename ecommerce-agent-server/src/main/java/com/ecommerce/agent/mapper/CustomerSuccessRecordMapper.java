package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.CustomerSuccessRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 客户成功记录Mapper接口
 */
@Mapper
public interface CustomerSuccessRecordMapper extends BaseMapper<CustomerSuccessRecord> {
}
