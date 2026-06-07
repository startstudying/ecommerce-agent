package com.ecommerce.agent.ai.gateway.summary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.summary.entity.ToolCallDailySummary;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface ToolCallDailySummaryMapper extends BaseMapper<ToolCallDailySummary> {

    @Delete("DELETE FROM tool_call_daily_summary WHERE tenant_id = #{tenantId} AND summary_date = #{dateStr}")
    int deleteByTenantAndDate(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr);

    @Insert("INSERT INTO tool_call_daily_summary " +
            "(tenant_id, summary_date, tool_code, call_count, success_count, failure_count, avg_latency_ms, created_at, updated_at) " +
            "SELECT " +
            "#{tenantId}, #{dateStr}, " +
            "tool_name, " +
            "COUNT(*), " +
            "SUM(CASE WHEN success = 1 THEN 1 ELSE 0 END), " +
            "SUM(CASE WHEN success = 0 OR success IS NULL THEN 1 ELSE 0 END), " +
            "IFNULL(ROUND(AVG(cost_ms)), 0), " +
            "#{now}, #{now} " +
            "FROM agent_tool_log " +
            "WHERE tenant_id = #{tenantId} AND DATE(created_at) = #{dateStr} " +
            "GROUP BY tool_name")
    int aggregateFromSources(@Param("tenantId") Long tenantId, @Param("dateStr") String dateStr,
                             @Param("now") LocalDateTime now);
}
