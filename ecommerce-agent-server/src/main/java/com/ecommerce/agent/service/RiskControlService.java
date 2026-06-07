package com.ecommerce.agent.service;

import com.ecommerce.agent.entity.RiskEvent;

/**
 * 风控服务接口
 */
public interface RiskControlService {

    /**
     * 风控等级枚举
     */
    enum RiskLevel {
        LOW,      // 低风险 - 提示用户
        MEDIUM,   // 中风险 - 二次验证
        HIGH,     // 高风险 - 阻断并转人工
        CRITICAL  // 严重风险 - 立即阻断
    }

    /**
     * 风险检查
     */
    RiskLevel checkRisk(Long userId, String eventType, Object eventData);

    /**
     * 记录风险事件
     */
    void recordRiskEvent(RiskEvent event);

    /**
     * 高频创建订单草稿检查
     */
    boolean checkFrequentOrderDraft(Long userId);

    /**
     * 高频取消检查
     */
    boolean checkFrequentCancel(Long userId);

    /**
     * 高频退款检查
     */
    boolean checkFrequentRefund(Long userId);

    /**
     * Prompt Injection检查
     */
    boolean checkPromptInjection(String input);

    /**
     * 大金额订单检查
     */
    boolean checkHighAmountOrder(Long userId, java.math.BigDecimal amount);

    /**
     * 检查是否查询他人数据
     */
    boolean checkAccessOthersData(Long userId, Long dataOwnerId);
}
