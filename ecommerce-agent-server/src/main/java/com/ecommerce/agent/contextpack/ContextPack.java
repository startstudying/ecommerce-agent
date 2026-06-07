package com.ecommerce.agent.contextpack;

import lombok.Builder;
import lombok.Data;

import java.util.Map;

/**
 * 上下文包值对象
 * 代表一个独立的上下文片段，包含内容、优先级和 Token 预算信息。
 */
@Data
@Builder
public class ContextPack {

    /** 包名称 */
    private String name;

    /** 优先级：1=最高，10=最低 */
    private int priority;

    /** 此包的 Token 预算上限 */
    private int tokenBudget;

    /** 实际使用的 Token 数 */
    private int actualTokens;

    /** 文本内容 */
    private String content;

    /** 内容是否被压缩/截断 */
    private boolean compressed;

    /** 附加元数据 */
    private Map<String, Object> metadata;

    /**
     * 判断是否超出 Token 预算
     */
    public boolean isOverBudget() {
        return actualTokens > tokenBudget;
    }
}
