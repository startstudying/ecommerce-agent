package com.ecommerce.agent.ai.gateway.eval.service;

import com.alibaba.fastjson2.JSON;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalResult;
import com.ecommerce.agent.ai.gateway.eval.entity.EvalSample;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * 评估评分服务
 * 基于多维度规则对评估结果进行评分（满分 100）
 *
 * <pre>
 * 评分规则 v1：
 *   - expected_intent matches actual_intent      → 30 分
 *   - expected_tool  matches actual_tool          → 30 分
 *   - expected_doc_ids 任一命中                   → 20 分
 *   - expected_answer_keywords 按命中比例          → 20 分
 *   - 总分 >= 80 → passed = 1
 * </pre>
 */
@Slf4j
@Service
public class EvalScoringService {

    private static final int SCORE_INTENT = 30;
    private static final int SCORE_TOOL = 30;
    private static final int SCORE_DOC_IDS = 20;
    private static final int SCORE_KEYWORDS = 20;
    private static final int PASS_THRESHOLD = 80;

    /**
     * 对评估结果进行多维度评分，并将分数、通过状态、评分详情写回 result 对象。
     *
     * @param result 评估结果（需已填充 actualIntent / actualTool / actualDocIds / actualOutput）
     * @param sample 评估样本（包含期望值）
     * @return 评分后的 EvalResult（同一引用）
     */
    public EvalResult score(EvalResult result, EvalSample sample) {
        if (result == null || sample == null) {
            log.warn("score called with null result or sample");
            return result;
        }

        int intentScore = scoreIntent(sample.getExpectedIntent(), result.getActualIntent());
        int toolScore = scoreTool(sample.getExpectedTool(), result.getActualTool());
        int docIdScore = scoreDocIds(sample.getExpectedDocIds(), result.getActualDocIds());
        int keywordScore = scoreKeywords(sample.getExpectedAnswerKeywords(), result.getActualOutput());

        int totalScore = intentScore + toolScore + docIdScore + keywordScore;

        result.setScore(BigDecimal.valueOf(totalScore).setScale(2, RoundingMode.HALF_UP));
        result.setPassed(totalScore >= PASS_THRESHOLD ? 1 : 0);

        // 构建评分详情 JSON
        Map<String, Object> detail = new HashMap<>();
        detail.put("intentScore", intentScore);
        detail.put("toolScore", toolScore);
        detail.put("docIdScore", docIdScore);
        detail.put("keywordScore", keywordScore);
        detail.put("totalScore", totalScore);
        detail.put("passed", totalScore >= PASS_THRESHOLD);
        result.setScoreDetail(JSON.toJSONString(detail));

        log.debug("Eval scoring result: total={}, intent={}, tool={}, doc={}, keyword={}, passed={}",
                totalScore, intentScore, toolScore, docIdScore, keywordScore, result.getPassed());

        return result;
    }

    // ---- 各维度评分 ----

    /**
     * 意图匹配：完全一致（忽略大小写）得 30 分，否则 0 分。
     * 期望或实际为空时得 0 分。
     */
    int scoreIntent(String expected, String actual) {
        if (isBlank(expected) || isBlank(actual)) {
            return 0;
        }
        return expected.equalsIgnoreCase(actual.trim()) ? SCORE_INTENT : 0;
    }

    /**
     * 工具匹配：完全一致（忽略大小写）得 30 分，否则 0 分。
     */
    int scoreTool(String expected, String actual) {
        if (isBlank(expected) || isBlank(actual)) {
            return 0;
        }
        return expected.equalsIgnoreCase(actual.trim()) ? SCORE_TOOL : 0;
    }

    /**
     * 文档 ID 匹配：期望文档 ID 列表中任意一个在实际文档 ID 列表中出现即得 20 分。
     * 文档 ID 以逗号分隔，比较时忽略大小写和首尾空格。
     */
    int scoreDocIds(String expectedDocIds, String actualDocIds) {
        if (isBlank(expectedDocIds) || isBlank(actualDocIds)) {
            return 0;
        }
        Set<String> actualSet = parseCommaSeparated(actualDocIds);
        for (String expectedId : parseCommaSeparated(expectedDocIds)) {
            if (actualSet.contains(expectedId)) {
                return SCORE_DOC_IDS;
            }
        }
        return 0;
    }

    /**
     * 关键词匹配：逐个检查期望关键词是否出现在实际输出中（忽略大小写）。
     * 得分 = 命中数 / 总关键词数 * 20（四舍五入取整）。
     * 期望关键词为空时得 0 分。
     */
    int scoreKeywords(String expectedKeywords, String actualOutput) {
        if (isBlank(expectedKeywords) || isBlank(actualOutput)) {
            return 0;
        }
        String[] keywords = expectedKeywords.split(",");
        if (keywords.length == 0) {
            return 0;
        }
        String lowerOutput = actualOutput.toLowerCase();
        int matchCount = 0;
        for (String kw : keywords) {
            String trimmed = kw.trim().toLowerCase();
            if (!trimmed.isEmpty() && lowerOutput.contains(trimmed)) {
                matchCount++;
            }
        }
        return (int) Math.round((double) matchCount / keywords.length * SCORE_KEYWORDS);
    }

    // ---- 工具方法 ----

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static Set<String> parseCommaSeparated(String value) {
        Set<String> result = new HashSet<>();
        if (value == null) {
            return result;
        }
        for (String part : value.split(",")) {
            String trimmed = part.trim().toLowerCase();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }
}
