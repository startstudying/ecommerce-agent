package com.ecommerce.agent.retention;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据保留策略 Mapper
 */
@Mapper
public interface DataRetentionPolicyMapper extends BaseMapper<DataRetentionPolicy> {
}
