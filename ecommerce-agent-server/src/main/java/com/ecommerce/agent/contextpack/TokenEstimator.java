package com.ecommerce.agent.contextpack;

import org.springframework.stereotype.Component;

/**
 * Token 估算工具
 * 使用启发式方法估算文本的 Token 数量。
 * 中文约 2 字符/Token，英文约 4 字符/Token，取加权平均 ~3 字符/Token 作为通用估算。
 */
@Component
public class TokenEstimator {

    /** 通用字符/Token 比率 */
    private static final double CHARS_PER_TOKEN = 3.0;

    /**
     * 估算文本的 Token 数量
     *
     * @param text 输入文本
     * @return 估算的 Token 数
     */
    public int estimateTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return (int) Math.ceil(text.length() / CHARS_PER_TOKEN);
    }

    /**
     * 将文本截断到指定 Token 预算内。
     * 尽量在句子边界（句号、感叹号、问号、换行）处截断。
     *
     * @param text       原始文本
     * @param maxTokens  最大 Token 数
     * @return 截断后的文本
     */
    public String truncateToTokenBudget(String text, int maxTokens) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        int maxChars = (int) (maxTokens * CHARS_PER_TOKEN);
        if (text.length() <= maxChars) {
            return text;
        }

        // 在预算范围内寻找最后一个句子边界
        String truncated = text.substring(0, maxChars);
        int lastSentenceEnd = findLastSentenceBoundary(truncated);

        if (lastSentenceEnd > maxChars / 2) {
            // 边界在合理位置，截断到句子末尾
            return truncated.substring(0, lastSentenceEnd + 1).trim();
        }

        // 找不到合适的句子边界，直接截断并添加省略号
        return truncated.trim() + "...";
    }

    /**
     * 查找文本中最后一个句子边界的位置
     */
    private int findLastSentenceBoundary(String text) {
        int lastBoundary = -1;
        for (int i = text.length() - 1; i >= 0; i--) {
            char c = text.charAt(i);
            if (c == '。' || c == '！' || c == '？' || c == '!' || c == '?' || c == '.' || c == '\n') {
                lastBoundary = i;
                break;
            }
        }
        return lastBoundary;
    }
}
