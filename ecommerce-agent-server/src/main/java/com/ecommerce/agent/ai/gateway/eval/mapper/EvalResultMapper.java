package com.ecommerce.agent.ai.gateway.eval.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 评估结果 Mapper
 */
@Mapper
public interface EvalResultMapper extends BaseMapper<EvalResult> {

    /**
     * 意图准确率：actual_intent = expected_intent 的数量
     */
    @Select("SELECT COUNT(*) FROM eval_result er " +
            "JOIN eval_sample es ON er.sample_id = es.id " +
            "WHERE er.tenant_id = #{tenantId} " +
            "AND er.actual_intent IS NOT NULL AND es.expected_intent IS NOT NULL " +
            "AND er.actual_intent = es.expected_intent")
    long countIntentMatch(@Param("tenantId") Long tenantId);

    /**
     * 有意图标注的总样本数
     */
    @Select("SELECT COUNT(*) FROM eval_result er " +
            "JOIN eval_sample es ON er.sample_id = es.id " +
            "WHERE er.tenant_id = #{tenantId} " +
            "AND er.actual_intent IS NOT NULL AND es.expected_intent IS NOT NULL")
    long countIntentTotal(@Param("tenantId") Long tenantId);

    /**
     * 工具准确率：actual_tool = expected_tool 的数量
     */
    @Select("SELECT COUNT(*) FROM eval_result er " +
            "JOIN eval_sample es ON er.sample_id = es.id " +
            "WHERE er.tenant_id = #{tenantId} " +
            "AND er.actual_tool IS NOT NULL AND es.expected_tool IS NOT NULL " +
            "AND er.actual_tool = es.expected_tool")
    long countToolMatch(@Param("tenantId") Long tenantId);

    /**
     * 有工具标注的总样本数
     */
    @Select("SELECT COUNT(*) FROM eval_result er " +
            "JOIN eval_sample es ON er.sample_id = es.id " +
            "WHERE er.tenant_id = #{tenantId} " +
            "AND er.actual_tool IS NOT NULL AND es.expected_tool IS NOT NULL")
    long countToolTotal(@Param("tenantId") Long tenantId);

    /**
     * RAG 命中数：actual_doc_ids 不为空
     */
    @Select("SELECT COUNT(*) FROM eval_result " +
            "WHERE tenant_id = #{tenantId} " +
            "AND actual_doc_ids IS NOT NULL AND actual_doc_ids != ''")
    long countRagHit(@Param("tenantId") Long tenantId);

    /**
     * RAG 总样本数
     */
    @Select("SELECT COUNT(*) FROM eval_result WHERE tenant_id = #{tenantId}")
    long countRagTotal(@Param("tenantId") Long tenantId);
}
