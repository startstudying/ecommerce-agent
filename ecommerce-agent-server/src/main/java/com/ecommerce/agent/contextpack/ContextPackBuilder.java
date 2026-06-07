package com.ecommerce.agent.contextpack;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 上下文包构建器
 * 从所有注册的 ContextPackProvider 收集上下文包，按优先级分配 Token 预算，
 * 压缩或丢弃超预算的低优先级包，最终组装为单一上下文字符串。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ContextPackBuilder {

    private final List<ContextPackProvider> providers;
    private final TokenEstimator tokenEstimator;

    /**
     * 根据请求上下文，从所有 Provider 收集上下文包。
     *
     * @param request 请求上下文
     * @return 构建好的上下文包列表（未做预算分配）
     */
    public List<ContextPack> build(ContextPackRequest request) {
        List<ContextPack> packs = new ArrayList<>();
        for (ContextPackProvider provider : providers) {
            try {
                ContextPack pack = provider.build(request);
                if (pack != null && pack.getContent() != null && !pack.getContent().isEmpty()) {
                    packs.add(pack);
                }
            } catch (Exception e) {
                log.warn("Failed to build context pack from provider '{}': {}",
                        provider.getName(), e.getMessage());
            }
        }
        return packs;
    }

    /**
     * 收集上下文包、分配 Token 预算、组装为最终上下文字符串。
     *
     * @param request      请求上下文
     * @param totalBudget  总 Token 预算
     * @return 组装后的上下文字符串
     */
    public String assemble(ContextPackRequest request, int totalBudget) {
        List<ContextPack> packs = build(request);
        return assemble(packs, totalBudget);
    }

    /**
     * 对已有的上下文包列表分配 Token 预算并组装为最终字符串。
     * 策略：
     * 1. 按优先级升序排列（priority 越小越优先）
     * 2. 高优先级包先获得完整预算
     * 3. 剩余预算分配给低优先级包
     * 4. 超预算的包被截断并标记 compressed
     * 5. 仍然超出总预算时，丢弃最低优先级的包
     * 6. 永远不丢弃 priority=1 的包（系统提示词）
     *
     * @param packs       上下文包列表
     * @param totalBudget 总 Token 预算
     * @return 组装后的上下文字符串
     */
    public String assemble(List<ContextPack> packs, int totalBudget) {
        if (packs == null || packs.isEmpty()) {
            return "";
        }

        // 1. 按优先级排序（升序，priority 越小越优先）
        List<ContextPack> sorted = packs.stream()
                .sorted(Comparator.comparingInt(ContextPack::getPriority))
                .collect(Collectors.toList());

        // 2. 分配 Token 预算
        int remainingBudget = totalBudget;
        List<ContextPack> included = new ArrayList<>();

        for (ContextPack pack : sorted) {
            if (remainingBudget <= 0 && pack.getPriority() > 1) {
                // 预算用尽，丢弃非系统提示词的包
                log.debug("Dropping context pack '{}' (priority={}) due to budget exhaustion",
                        pack.getName(), pack.getPriority());
                continue;
            }

            // 计算实际 Token 数
            int actualTokens = tokenEstimator.estimateTokens(pack.getContent());
            pack.setActualTokens(actualTokens);

            // 分配预算：取 请求预算 和 剩余预算 的较小值
            int allocatedBudget = Math.min(pack.getTokenBudget(), remainingBudget);

            if (actualTokens <= allocatedBudget) {
                // 在预算内，直接包含
                pack.setTokenBudget(allocatedBudget);
                remainingBudget -= actualTokens;
                included.add(pack);
            } else if (pack.getPriority() == 1) {
                // 系统提示词永不丢弃，强制截断
                String truncated = tokenEstimator.truncateToTokenBudget(pack.getContent(), allocatedBudget);
                pack.setContent(truncated);
                pack.setActualTokens(tokenEstimator.estimateTokens(truncated));
                pack.setCompressed(true);
                pack.setTokenBudget(allocatedBudget);
                remainingBudget -= pack.getActualTokens();
                included.add(pack);
                log.info("Truncated system prompt pack to {} tokens", pack.getActualTokens());
            } else if (allocatedBudget > 0) {
                // 截断内容以适应预算
                String truncated = tokenEstimator.truncateToTokenBudget(pack.getContent(), allocatedBudget);
                pack.setContent(truncated);
                pack.setActualTokens(tokenEstimator.estimateTokens(truncated));
                pack.setCompressed(true);
                pack.setTokenBudget(allocatedBudget);
                remainingBudget -= pack.getActualTokens();
                included.add(pack);
                log.debug("Compressed context pack '{}' to {} tokens (allocated={})",
                        pack.getName(), pack.getActualTokens(), allocatedBudget);
            } else {
                // 预算为 0，丢弃
                log.debug("Dropping context pack '{}' (priority={}) — no budget remaining",
                        pack.getName(), pack.getPriority());
            }
        }

        // 3. 如果仍然超出总预算，从最低优先级开始丢弃（保护 priority=1）
        int totalUsed = included.stream().mapToInt(ContextPack::getActualTokens).sum();
        while (totalUsed > totalBudget && included.size() > 1) {
            // 找到优先级最低的非系统提示词包
            int lowestIdx = -1;
            int lowestPriority = Integer.MIN_VALUE;
            for (int i = 0; i < included.size(); i++) {
                ContextPack p = included.get(i);
                if (p.getPriority() > 1 && p.getPriority() > lowestPriority) {
                    lowestPriority = p.getPriority();
                    lowestIdx = i;
                }
            }
            if (lowestIdx >= 0) {
                ContextPack removed = included.remove(lowestIdx);
                totalUsed -= removed.getActualTokens();
                log.info("Dropped context pack '{}' (priority={}) to fit total budget",
                        removed.getName(), removed.getPriority());
            } else {
                break;
            }
        }

        // 4. 组装为最终字符串
        return assembleContent(included);
    }

    /**
     * 将上下文包列表组装为带章节标题的上下文字符串
     */
    private String assembleContent(List<ContextPack> packs) {
        if (packs.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < packs.size(); i++) {
            ContextPack pack = packs.get(i);
            if (i > 0) {
                sb.append("\n\n");
            }
            sb.append("### ").append(pack.getName()).append("\n");
            sb.append(pack.getContent());
        }
        return sb.toString();
    }
}
