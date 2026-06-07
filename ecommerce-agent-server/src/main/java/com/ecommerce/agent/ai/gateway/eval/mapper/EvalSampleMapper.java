package com.ecommerce.agent.ai.gateway.eval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalSample;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评估样本 Mapper
 */
@Mapper
public interface EvalSampleMapper extends BaseMapper<EvalSample> {
}
