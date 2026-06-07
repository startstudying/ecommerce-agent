package com.ecommerce.agent.policy;

/**
 * 策略接口
 * 所有策略实现必须实现此接口
 */
public interface Policy {

    /**
     * 获取策略名称
     *
     * @return 策略名称
     */
    String getName();

    /**
     * 获取执行顺序，数字越小越先执行
     *
     * @return 执行顺序
     */
    int getOrder();

    /**
     * 评估策略
     *
     * @param context 策略上下文
     * @return 策略结果
     */
    PolicyResult evaluate(PolicyContext context);
}
