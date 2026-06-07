package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.OnboardingProgress;

import java.util.List;

/**
 * 商户引导进度 Service
 */
public interface OnboardingProgressService {

    /**
     * 获取引导进度列表（无记录时自动初始化默认步骤）
     */
    List<OnboardingProgress> getProgress(Long tenantId, Long shopId);

    /**
     * 完成某个引导步骤
     */
    OnboardingProgress completeStep(Long tenantId, Long shopId, String stepKey);
}
