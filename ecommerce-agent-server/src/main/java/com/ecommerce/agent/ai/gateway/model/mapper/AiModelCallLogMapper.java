package com.ecommerce.agent.ai.gateway.model.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.metrics.entity.AiCostDailySummary;
import com.ecommerce.agent.ai.gateway.model.entity.AiModelCallLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;

/**
 * AI 模型调用日志 Mapper
 */
@Mapper
public interface AiModelCallLogMapper extends BaseMapper<AiModelCallLog> {

    /**
     * 按日期聚合成本数据，按 tenant_id, shop_id, scene, model_code 分组
     */
    @Select("SELECT " +
            "tenant_id AS tenantId, " +
            "shop_id AS shopId, " +
            "scene, " +
            "model_code AS modelCode, " +
            "COUNT(*) AS requestCount, " +
            "SUM(CASE WHEN success = 1 THEN 1 ELSE 0 END) AS successCount, " +
            "SUM(CASE WHEN success = 0 THEN 1 ELSE 0 END) AS failCount, " +
            "SUM(IFNULL(input_tokens, 0)) AS inputTokens, " +
            "SUM(IFNULL(output_tokens, 0)) AS outputTokens, " +
            "SUM(IFNULL(total_tokens, 0)) AS totalTokens, " +
            "ROUND(AVG(IFNULL(latency_ms, 0))) AS avgLatencyMs " +
            "FROM ai_model_call_log " +
            "WHERE DATE(created_at) = #{date} " +
            "GROUP BY tenant_id, shop_id, scene, model_code")
    List<AiCostDailySummary> aggregateByDate(@Param("date") LocalDate date);
}
