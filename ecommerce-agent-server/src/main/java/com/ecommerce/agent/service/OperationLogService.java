package com.ecommerce.agent.service;

import com.ecommerce.agent.service.api.OperationLogApi;

/**
 * 操作日志服务接口
 */
public interface OperationLogService extends OperationLogApi {

    /**
     * 记录操作日志
     *
     * @param module 模块名称
     * @param action 操作动作
     * @param detail 操作详情
     */
    void log(String module, String action, String detail);

    /**
     * 记录操作日志（带目标ID）
     *
     * @param module   模块名称
     * @param action   操作动作
     * @param targetId 目标对象ID
     * @param detail   操作详情
     */
    void log(String module, String action, Long targetId, String detail);
}
