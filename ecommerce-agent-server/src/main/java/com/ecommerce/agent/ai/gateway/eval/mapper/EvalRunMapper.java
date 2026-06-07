package com.ecommerce.agent.ai.gateway.eval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalRun;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评估运行 Mapper
 */
@Mapper
public interface EvalRunMapper extends BaseMapper<EvalRun> {
}
