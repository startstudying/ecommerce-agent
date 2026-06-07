package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.LeadForm;
import org.apache.ibatis.annotations.Mapper;

/**
 * 销售线索Mapper接口
 */
@Mapper
public interface LeadFormMapper extends BaseMapper<LeadForm> {
}
