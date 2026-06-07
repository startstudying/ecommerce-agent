package com.ecommerce.agent.ai.gateway.summary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.summary.entity.AiMetricDailySummary;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;

@Mapper
public interface AiMetricDailySummaryMapper extends BaseMapper<AiMetricDailySummary> {

    @Delete("DELETE FROM ai_metric_daily_summary WHERE tenant_id = #{tenantId} AND summary_date = #{dateStr}")
    int deleteByTenantAndDate(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr);

    @Insert("INSERT INTO ai_metric_daily_summary " +
            "(tenant_id, summary_date, total_requests, fast_path_count, rag_path_count, " +
            "tool_path_count, agent_path_count, total_tokens, total_cost, avg_latency_ms, " +
            "model_call_count, model_failure_count, tool_call_count, tool_failure_count, " +
            "guardrail_block_count, created_at, updated_at) " +
            "SELECT " +
            "#{tenantId}, #{dateStr}, " +
            // total_requests
            "(SELECT COUNT(*) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // fast_path_count
            "(SELECT COUNT(*) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND execution_path = 'FAST_PATH'), " +
            // rag_path_count
            "(SELECT COUNT(*) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND execution_path = 'RAG_PATH'), " +
            // tool_path_count
            "(SELECT COUNT(*) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND execution_path = 'TOOL_PATH'), " +
            // agent_path_count
            "(SELECT COUNT(*) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND execution_path = 'AGENT_PATH'), " +
            // total_tokens
            "(SELECT IFNULL(SUM(total_tokens), 0) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // total_cost
            "(SELECT IFNULL(SUM(total_cost), 0) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // avg_latency_ms
            "(SELECT IFNULL(ROUND(AVG(latency_ms)), 0) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // model_call_count
            "(SELECT COUNT(*) FROM ai_model_call_log WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // model_failure_count
            "(SELECT COUNT(*) FROM ai_model_call_log WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND success = 0), " +
            // tool_call_count
            "(SELECT COUNT(*) FROM agent_tool_log WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr}), " +
            // tool_failure_count
            "(SELECT COUNT(*) FROM agent_tool_log WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND success = 0), " +
            // guardrail_block_count
            "(SELECT COUNT(*) FROM guardrail_check_log WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} AND blocked = 1), " +
            "#{now}, #{now}")
    int aggregateFromSources(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr,
                             @Param("now") LocalDateTime now);
}
