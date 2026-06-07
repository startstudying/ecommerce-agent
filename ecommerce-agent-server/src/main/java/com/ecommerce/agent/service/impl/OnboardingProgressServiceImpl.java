package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.entity.OnboardingProgress;
import com.ecommerce.agent.mapper.OnboardingProgressMapper;
import com.ecommerce.agent.service.OnboardingProgressService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商户引导进度 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OnboardingProgressServiceImpl implements OnboardingProgressService {

    private final OnboardingProgressMapper onboardingMapper;

    private static final String[][] DEFAULT_STEPS = {
            {"shop_info", "完善店铺信息"},
            {"agent_config", "配置Agent风格"},
            {"shipping_policy", "设置发货政策"},
            {"return_policy", "设置退货政策"},
            {"add_products", "添加商品"},
            {"add_faq", "添加FAQ知识库"},
            {"test_agent", "测试Agent"}
    };

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<OnboardingProgress> getProgress(Long tenantId, Long shopId) {
        List<OnboardingProgress> list = onboardingMapper.selectList(
                new LambdaQueryWrapper<OnboardingProgress>()
                        .eq(OnboardingProgress::getTenantId, tenantId)
                        .eq(OnboardingProgress::getShopId, shopId)
                        .orderByAsc(OnboardingProgress::getId)
        );

        if (list.isEmpty()) {
            list = initDefaultSteps(tenantId, shopId);
        }

        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OnboardingProgress completeStep(Long tenantId, Long shopId, String stepKey) {
        OnboardingProgress progress = onboardingMapper.selectOne(
                new LambdaQueryWrapper<OnboardingProgress>()
                        .eq(OnboardingProgress::getTenantId, tenantId)
                        .eq(OnboardingProgress::getShopId, shopId)
                        .eq(OnboardingProgress::getStepKey, stepKey)
        );

        if (progress == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "步骤不存在: " + stepKey);
        }

        if (progress.getCompleted() != null && progress.getCompleted() == 1) {
            return progress;
        }

        progress.setCompleted(1);
        progress.setCompletedAt(LocalDateTime.now());
        onboardingMapper.updateById(progress);

        log.info("Onboarding step completed: tenantId={}, shopId={}, step={}", tenantId, shopId, stepKey);
        return progress;
    }

    private List<OnboardingProgress> initDefaultSteps(Long tenantId, Long shopId) {
        for (String[] step : DEFAULT_STEPS) {
            OnboardingProgress p = new OnboardingProgress();
            p.setTenantId(tenantId);
            p.setShopId(shopId);
            p.setStepKey(step[0]);
            p.setStepName(step[1]);
            p.setCompleted(0);
            p.setCreatedAt(LocalDateTime.now());
            onboardingMapper.insert(p);
        }

        return onboardingMapper.selectList(
                new LambdaQueryWrapper<OnboardingProgress>()
                        .eq(OnboardingProgress::getTenantId, tenantId)
                        .eq(OnboardingProgress::getShopId, shopId)
                        .orderByAsc(OnboardingProgress::getId)
        );
    }
}
