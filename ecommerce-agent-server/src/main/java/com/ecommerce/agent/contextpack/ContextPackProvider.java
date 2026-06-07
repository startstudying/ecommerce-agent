package com.ecommerce.agent.contextpack;

/**
 * 上下文包提供者接口
 * 各模块实现此接口以注册自己的上下文片段。
 * Spring 容器中所有实现 Bean 会被自动收集到 ContextPackBuilder。
 */
public interface ContextPackProvider {

    /**
     * 提供者名称（唯一标识）
     */
    String getName();

    /**
     * 默认优先级（1=最高，10=最低）
     */
    int getDefaultPriority();

    /**
     * 默认 Token 预算
     */
    int getDefaultTokenBudget();

    /**
     * 根据请求上下文构建上下文包
     *
     * @param request 请求上下文
     * @return 构建好的上下文包
     */
    ContextPack build(ContextPackRequest request);
}
