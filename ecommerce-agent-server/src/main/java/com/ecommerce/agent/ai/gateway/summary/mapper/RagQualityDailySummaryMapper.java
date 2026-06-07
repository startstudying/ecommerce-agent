package com.ecommerce.agent.ai.gateway.summary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.summary.entity.RagQualityDailySummary;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface RagQualityDailySummaryMapper extends BaseMapper<RagQualityDailySummary> {

    @Delete("DELETE FROM rag_quality_daily_summary WHERE tenant_id = #{tenantId} AND summary_date = #{dateStr}")
    int deleteByTenantAndDate(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr);

    @Insert("INSERT INTO rag_quality_daily_summary " +
            "(tenant_id, summary_date, total_searches, hit_count, miss_count, hit_rate, avg_result_count, created_at, updated_at) " +
            "SELECT " +
            "#{tenantId}, #{dateStr}, " +
            // total_searches: RAG_PATH trace steps
            "(SELECT COUNT(*) FROM ai_trace_step ts " +
            "  JOIN ai_request_trace t ON ts.trace_id = t.trace_id " +
            "  WHERE t.tenant_id = #{tenantId} AND ts.step_type = 'RAG_PATH' AND DATE(ts.created_at) = #{dateStr}), " +
            // hit_count: successful RAG steps (success = 1)
            "(SELECT COUNT(*) FROM ai_trace_step ts " +
            "  JOIN ai_request_trace t ON ts.trace_id = t.trace_id " +
            "  WHERE t.tenant_id = #{tenantId} AND ts.step_type = 'RAG_PATH' AND ts.success = 1 AND DATE(ts.created_at) = #{dateStr}), " +
            // miss_count: failed RAG steps
            "(SELECT COUNT(*) FROM ai_trace_step ts " +
            "  JOIN ai_request_trace t ON ts.trace_id = t.trace_id " +
            "  WHERE t.tenant_id = #{tenantId} AND ts.step_type = 'RAG_PATH' AND (ts.success = 0 OR ts.success IS NULL) AND DATE(ts.created_at) = #{dateStr}), " +
            // hit_rate
            "(SELECT CASE WHEN COUNT(*) > 0 " +
            "  THEN ROUND(SUM(CASE WHEN ts.success = 1 THEN 1 ELSE 0 END) * 1.0 / COUNT(*), 4) " +
            "  ELSE 0 END " +
            "  FROM ai_trace_step ts " +
            "  JOIN ai_request_trace t ON ts.trace_id = t.trace_id " +
            "  WHERE t.tenant_id = #{tenantId} AND ts.step_type = 'RAG_PATH' AND DATE(ts.created_at) = #{dateStr}), " +
            // avg_result_count: not tracked at trace level, default 0
            "0, " +
            "#{now}, #{now}")
    int aggregateFromSources(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr,
                             @Param("now") LocalDateTime now);
}
