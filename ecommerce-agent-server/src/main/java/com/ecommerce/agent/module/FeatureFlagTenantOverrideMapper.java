package com.ecommerce.agent.module;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 功能开关租户覆盖 Mapper
 */
@Mapper
public interface FeatureFlagTenantOverrideMapper extends BaseMapper<FeatureFlagTenantOverride> {
}
