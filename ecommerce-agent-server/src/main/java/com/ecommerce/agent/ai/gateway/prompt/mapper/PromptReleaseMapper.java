package com.ecommerce.agent.ai.gateway.prompt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptRelease;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提示词发布记录 Mapper
 */
@Mapper
public interface PromptReleaseMapper extends BaseMapper<PromptRelease> {
}
