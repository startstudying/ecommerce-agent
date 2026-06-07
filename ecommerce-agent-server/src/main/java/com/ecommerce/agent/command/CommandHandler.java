package com.ecommerce.agent.command;

/**
 * 命令处理器接口
 * 每个命令类型对应一个处理器实现
 *
 * @param <T> 命令类型
 * @param <R> 返回类型
 */
public interface CommandHandler<T extends Command<R>, R> {

    /**
     * 处理命令
     *
     * @param command 命令对象
     * @return 处理结果
     */
    R handle(T command);

    /**
     * 获取此处理器支持的命令类型
     */
    String getCommandType();
}
