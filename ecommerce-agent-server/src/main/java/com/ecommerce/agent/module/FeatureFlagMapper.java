package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 功能开关 Mapper
 */
@Mapper
public interface FeatureFlagMapper extends BaseMapper<FeatureFlag> {
}
