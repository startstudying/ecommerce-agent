package com.ecommerce.agent.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.entity.TokenUsageLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * Token消耗日志Mapper接口
 */
@Mapper
public interface TokenUsageLogMapper extends BaseMapper<TokenUsageLog> {
}
