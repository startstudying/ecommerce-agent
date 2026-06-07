package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.dto.response.ProductResponse;
import com.ecommerce.agent.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 商品上下文包提供者
 * 根据用户消息中的关键词搜索相关商品作为上下文。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductContextPackProvider implements ContextPackProvider {

    private final ProductService productService;

    @Override
    public String getName() {
        return "product-context";
    }

    @Override
    public int getDefaultPriority() {
        return 4;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 1000;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        String userMessage = request.getUserMessage();
        if (userMessage == null || userMessage.isBlank()) {
            return null;
        }

        // 从用户消息中提取关键词进行商品搜索
        String keyword = extractKeyword(userMessage);
        if (keyword == null) {
            return null;
        }

        try {
            PageResult<ProductResponse> result = productService.searchProducts(keyword, 1, 5);
            if (result == null || result.getList() == null || result.getList().isEmpty()) {
                return null;
            }

            StringBuilder sb = new StringBuilder();
            sb.append("相关商品 (关键词: ").append(keyword).append("):\n");
            for (ProductResponse p : result.getList()) {
                sb.append("- ").append(p.getProductName());
                if (p.getBrand() != null) {
                    sb.append(" | 品牌:").append(p.getBrand());
                }
                sb.append(" | 价格:\u00a5").append(p.getPriceMin())
                        .append("~\u00a5").append(p.getPriceMax());
                if (p.getSalesCount() != null) {
                    sb.append(" | 销量:").append(p.getSalesCount());
                }
                sb.append("\n");
            }

            return ContextPack.builder()
                    .name(getName())
                    .priority(getDefaultPriority())
                    .tokenBudget(getDefaultTokenBudget())
                    .content(sb.toString())
                    .compressed(false)
                    .metadata(Map.of("keyword", keyword, "resultCount", result.getList().size()))
                    .build();
        } catch (Exception e) {
            log.debug("Failed to search products with keyword '{}': {}", keyword, e.getMessage());
            return null;
        }
    }

    /**
     * 从用户消息中提取商品搜索关键词
     * 去除标点符号和常见停用词，取有意义的名词短语
     */
    private String extractKeyword(String message) {
        // 去除标点符号（ASCII + 通用标点Unicode范围）和空白
        String cleaned = message.replaceAll("[\\p{Punct}\\p{IsPunctuation}\\s]+", " ").trim();
        if (cleaned.isEmpty()) {
            return null;
        }

        // 移除常见无意义前缀
        String[] prefixes = {
                "我想", "我要", "帮我", "请问", "有没有", "推荐", "搜索", "查找", "查询",
                "看看", "找找", "什么", "哪个", "多少钱", "价格", "怎么买"
        };
        for (String prefix : prefixes) {
            if (cleaned.startsWith(prefix)) {
                cleaned = cleaned.substring(prefix.length()).trim();
            }
        }

        if (cleaned.isEmpty() || cleaned.length() < 2) {
            // 回退：使用原始消息的前 20 个字符作为关键词
            cleaned = message.length() > 20 ? message.substring(0, 20) : message;
        }

        return cleaned.isEmpty() ? null : cleaned;
    }
}
