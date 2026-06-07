package com.ecommerce.agent.billing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.billing.dto.UsageStatsDTO;
import com.ecommerce.agent.billing.entity.PackagePlan;
import com.ecommerce.agent.billing.entity.UsageRecord;
import com.ecommerce.agent.billing.mapper.UsageRecordMapper;
import com.ecommerce.agent.billing.service.UsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * 用量记录服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UsageServiceImpl extends ServiceImpl<UsageRecordMapper, UsageRecord> implements UsageService {

    private static final DateTimeFormatter PERIOD_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM");

    @Override
    public void recordAgentChat(Long tenantId, Long shopId, Long userId, String sessionId, int tokenCount) {
        UsageRecord record = new UsageRecord();
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setUsageType(UsageRecord.TYPE_AGENT_CHAT);
        record.setUsageCount(1);
        record.setPeriod(getCurrentPeriod());
        record.setRelatedSessionId(sessionId);
        record.setRelatedUserId(userId);

        baseMapper.insert(record);
        log.debug("Recorded agent chat usage: tenantId={}, sessionId={}", tenantId, sessionId);
    }

    @Override
    public void recordTokenUsage(Long tenantId, Long shopId, String sessionId, Long userId,
                                String model, int promptTokens, int completionTokens) {
        int totalTokens = promptTokens + completionTokens;

        UsageRecord record = new UsageRecord();
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setUsageType(UsageRecord.TYPE_TOKEN);
        record.setUsageCount(totalTokens);
        record.setPeriod(getCurrentPeriod());
        record.setRelatedSessionId(sessionId);
        record.setRelatedUserId(userId);
        // 可以存储更多元数据

        baseMapper.insert(record);
        log.debug("Recorded token usage: tenantId={}, tokens={}", tenantId, totalTokens);
    }

    @Override
    public void recordToolCall(Long tenantId, Long shopId, String sessionId, String toolName) {
        UsageRecord record = new UsageRecord();
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setUsageType(UsageRecord.TYPE_TOOL_CALL);
        record.setUsageCount(1);
        record.setPeriod(getCurrentPeriod());
        record.setRelatedSessionId(sessionId);

        baseMapper.insert(record);
    }

    @Override
    public void recordOrderDraft(Long tenantId, Long shopId, Long userId) {
        UsageRecord record = new UsageRecord();
        record.setTenantId(tenantId);
        record.setShopId(shopId);
        record.setUsageType(UsageRecord.TYPE_ORDER_DRAFT);
        record.setUsageCount(1);
        record.setPeriod(getCurrentPeriod());
        record.setRelatedUserId(userId);

        baseMapper.insert(record);
    }

    @Override
    public int getCurrentMonthAgentChats(Long tenantId) {
        String period = getCurrentPeriod();

        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UsageRecord::getTenantId, tenantId)
               .eq(UsageRecord::getUsageType, UsageRecord.TYPE_AGENT_CHAT)
               .eq(UsageRecord::getPeriod, period);

        Integer sum = baseMapper.selectSum(wrapper);
        return sum != null ? sum : 0;
    }

    @Override
    public long getCurrentMonthTokens(Long tenantId) {
        String period = getCurrentPeriod();

        LambdaQueryWrapper<UsageRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UsageRecord::getTenantId, tenantId)
               .eq(UsageRecord::getUsageType, UsageRecord.TYPE_TOKEN)
               .eq(UsageRecord::getPeriod, period);

        Integer sum = baseMapper.selectSum(wrapper);
        return sum != null ? sum : 0;
    }

    @Override
    public int getUsedStorageGb(Long tenantId, Long shopId) {
        // TODO: 实际计算存储使用量
        return 0;
    }

    /**
     * 获取当前统计周期
     */
    private String getCurrentPeriod() {
        return LocalDate.now().format(PERIOD_FORMATTER);
    }
}
