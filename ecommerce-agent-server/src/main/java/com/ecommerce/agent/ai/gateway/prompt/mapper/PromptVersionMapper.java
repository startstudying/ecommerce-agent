package com.ecommerce.agent.ai.gateway.prompt.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.prompt.entity.PromptVersion;
import org.apache.ibatis.annotations.Mapper;

/**
 * 提示词版本 Mapper
 */
@Mapper
public interface PromptVersionMapper extends BaseMapper<PromptVersion> {
}
