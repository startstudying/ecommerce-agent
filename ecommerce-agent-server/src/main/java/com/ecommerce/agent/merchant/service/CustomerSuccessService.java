package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.entity.CustomerSuccessRecord;
import com.ecommerce.agent.mapper.CustomerSuccessRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 客户成功服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerSuccessService {

    private final CustomerSuccessRecordMapper customerSuccessRecordMapper;

    /**
     * 创建客户成功记录
     */
    public CustomerSuccessRecord createRecord(CustomerSuccessRecord record) {
        record.setCreatedAt(LocalDateTime.now());
        record.setUpdatedAt(LocalDateTime.now());
        customerSuccessRecordMapper.insert(record);
        log.info("客户成功记录已创建: tenantId={}", record.getTenantId());
        return record;
    }

    /**
     * 更新客户成功记录
     */
    public CustomerSuccessRecord updateRecord(Long id, CustomerSuccessRecord update) {
        CustomerSuccessRecord existing = customerSuccessRecordMapper.selectById(id);
        if (existing == null) {
            throw new IllegalArgumentException("记录不存在: " + id);
        }
        if (update.getIndustry() != null) existing.setIndustry(update.getIndustry());
        if (update.getTrialGoal() != null) existing.setTrialGoal(update.getTrialGoal());
        if (update.getFollowUpNote() != null) existing.setFollowUpNote(update.getFollowUpNote());
        if (update.getNextFollowUpAt() != null) existing.setNextFollowUpAt(update.getNextFollowUpAt());
        if (update.getIntentLevel() != null) existing.setIntentLevel(update.getIntentLevel());
        if (update.getChurnRisk() != null) existing.setChurnRisk(update.getChurnRisk());
        if (update.getIsActive() != null) existing.setIsActive(update.getIsActive());
        existing.setUpdatedAt(LocalDateTime.now());
        customerSuccessRecordMapper.updateById(existing);
        return existing;
    }

    /**
     * 获取客户成功记录列表（分页）
     */
    public Page<CustomerSuccessRecord> getRecordList(int page, int size, Integer churnRisk, Integer intentLevel) {
        Page<CustomerSuccessRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<CustomerSuccessRecord> qw = new LambdaQueryWrapper<>();
        if (churnRisk != null) {
            qw.eq(CustomerSuccessRecord::getChurnRisk, churnRisk);
        }
        if (intentLevel != null) {
            qw.eq(CustomerSuccessRecord::getIntentLevel, intentLevel);
        }
        qw.orderByDesc(CustomerSuccessRecord::getUpdatedAt);
        return customerSuccessRecordMapper.selectPage(pageParam, qw);
    }

    /**
     * 获取待跟进记录（下次跟进时间在指定范围内）
     */
    public List<CustomerSuccessRecord> getPendingFollowUps(int limit) {
        return customerSuccessRecordMapper.selectList(
                new LambdaQueryWrapper<CustomerSuccessRecord>()
                        .isNotNull(CustomerSuccessRecord::getNextFollowUpAt)
                        .le(CustomerSuccessRecord::getNextFollowUpAt, LocalDateTime.now().plusDays(3))
                        .orderByAsc(CustomerSuccessRecord::getNextFollowUpAt)
                        .last("LIMIT " + limit)
        );
    }

    /**
     * 根据 tenantId 获取记录
     */
    public CustomerSuccessRecord getByTenantId(Long tenantId) {
        return customerSuccessRecordMapper.selectOne(
                new LambdaQueryWrapper<CustomerSuccessRecord>()
                        .eq(CustomerSuccessRecord::getTenantId, tenantId)
                        .last("LIMIT 1")
        );
    }
}
