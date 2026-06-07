package com.ecommerce.agent.rag.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.rag.entity.KbDocument;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface KbDocumentMapper extends BaseMapper<KbDocument> {
}
