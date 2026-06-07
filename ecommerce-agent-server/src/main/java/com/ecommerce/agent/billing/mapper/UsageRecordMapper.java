package com.ecommerce.agent.billing.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.ecommerce.agent.billing.entity.UsageRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用量记录 Mapper
 */
@Mapper
public interface UsageRecordMapper extends BaseMapper<UsageRecord> {

    /**
     * 统计用量总和
     */
    @Select("SELECT COALESCE(SUM(usage_count), 0) FROM usage_record ${ew.customSqlSegment}")
    Integer selectSum(@Param(Constants.WRAPPER) Wrapper<UsageRecord> wrapper);

    /**
     * 统计租户当月Agent对话次数
     */
    @Select("SELECT COALESCE(SUM(usage_count), 0) FROM usage_record " +
            "WHERE tenant_id = #{tenantId} AND usage_type = 'AGENT_CHAT' AND period = #{period}")
    int sumAgentChatsByPeriod(@Param("tenantId") Long tenantId, @Param("period") String period);

    /**
     * 统计租户当月Token使用
     */
    @Select("SELECT COALESCE(SUM(usage_count), 0) FROM usage_record " +
            "WHERE tenant_id = #{tenantId} AND usage_type = 'TOKEN' AND period = #{period}")
    long sumTokensByPeriod(@Param("tenantId") Long tenantId, @Param("period") String period);
}
