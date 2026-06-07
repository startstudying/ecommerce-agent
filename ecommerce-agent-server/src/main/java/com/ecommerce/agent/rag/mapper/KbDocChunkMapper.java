package com.ecommerce.agent.rag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.rag.entity.KbDocChunk;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KbDocChunkMapper extends BaseMapper<KbDocChunk> {
}
