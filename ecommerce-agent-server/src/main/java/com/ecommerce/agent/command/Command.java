package com.ecommerce.agent.command;

/**
 * 命令基础接口
 * 所有高风险操作命令必须实现此接口，提供幂等键和命令类型
 *
 * @param <T> 命令返回类型
 */
public interface Command<T> {

    /**
     * 获取幂等键，用于防止重复执行
     */
    String getIdempotencyKey();

    /**
     * 获取命令类型标识
     */
    String getCommandType();
}
