package com.ecommerce.agent.ai.gateway.eval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalDataset;
import org.apache.ibatis.annotations.Mapper;

/**
 * 评估数据集 Mapper
 */
@Mapper
public interface EvalDatasetMapper extends BaseMapper<EvalDataset> {
}
