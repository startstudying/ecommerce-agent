package com.ecommerce.agent.ai.gateway.summary.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.agent.ai.gateway.summary.entity.MerchantDashboardSummary;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MerchantDashboardSummaryMapper extends BaseMapper<MerchantDashboardSummary> {

    @Delete("DELETE FROM merchant_dashboard_summary WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND summary_date = #{dateStr}")
    int deleteByDateAndShop(@Param("tenantId") Long tenantId, @Param("shopId") Long shopId, @Param("dateStr") String dateStr);

    @Insert("INSERT INTO merchant_dashboard_summary " +
            "(tenant_id, shop_id, summary_date, today_orders, today_sales, agent_sessions, " +
            "auto_replied_count, human_takeover_count, knowledge_hits, unresolved_questions, " +
            "after_sale_count, risk_event_count, token_usage, satisfaction_rate, created_at, updated_at) " +
            "SELECT " +
            "#{tenantId}, #{shopId}, #{dateStr}, " +
            "(SELECT COUNT(*) FROM sales_order WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT IFNULL(SUM(payable_amount), 0) FROM sales_order WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT COUNT(*) FROM agent_session WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "0, " +
            "(SELECT COUNT(*) FROM customer_service_ticket WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT IFNULL(SUM(hit_count), 0) FROM knowledge_item WHERE tenant_id = #{tenantId} AND shop_id = #{shopId}), " +
            "(SELECT COUNT(*) FROM customer_service_ticket WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND status IN (1, 2, 3) AND DATE(created_at) = #{dateStr}), " +
            "(SELECT COUNT(*) FROM after_sale WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT COUNT(*) FROM risk_event WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT IFNULL(SUM(total_tokens), 0) FROM ai_request_trace WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND DATE(created_at) = #{dateStr}), " +
            "(SELECT IFNULL(AVG(rating), 0) FROM ai_quality_feedback WHERE tenant_id = #{tenantId} AND shop_id = #{shopId} AND rating IS NOT NULL AND DATE(created_at) = #{dateStr}), " +
            "#{now}, #{now}")
    int aggregateFromSources(@Param("tenantId") Long tenantId, @Param("shopId") Long shopId,
                             @Param("dateStr") String dateStr, @Param("now") LocalDateTime now);

    @Select("SELECT DISTINCT tenant_id FROM tenant WHERE status = 1")
    List<Long> selectAllTenantIds();

    @Select("SELECT DISTINCT shop_id FROM sales_order WHERE tenant_id = #{tenantId} AND shop_id IS NOT NULL " +
            "UNION " +
            "SELECT DISTINCT shop_id FROM agent_session WHERE tenant_id = #{tenantId} AND shop_id IS NOT NULL")
    List<Long> selectShopIdsByTenant(@Param("tenantId") Long tenantId);
}
