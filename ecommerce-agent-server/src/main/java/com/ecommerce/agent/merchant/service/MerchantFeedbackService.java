package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.entity.MerchantFeedback;
import com.ecommerce.agent.merchant.dto.MerchantFeedbackRequest;
import com.ecommerce.agent.mapper.MerchantFeedbackMapper;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 商户反馈服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MerchantFeedbackService {

    private final MerchantFeedbackMapper merchantFeedbackMapper;

    /** 合法的反馈类型 */
    private static final List<String> VALID_FEEDBACK_TYPES = Arrays.asList(
            "ANSWER_QUALITY", "MISSING_FEATURE", "PRODUCT_IMPORT",
            "KNOWLEDGE_BASE", "PRICING", "OTHER"
    );

    /** 反馈类型中文映射 */
    private static final Map<String, String> FEEDBACK_TYPE_LABELS = new HashMap<>();
    static {
        FEEDBACK_TYPE_LABELS.put("ANSWER_QUALITY", "回答质量");
        FEEDBACK_TYPE_LABELS.put("MISSING_FEATURE", "功能缺失");
        FEEDBACK_TYPE_LABELS.put("PRODUCT_IMPORT", "商品导入");
        FEEDBACK_TYPE_LABELS.put("KNOWLEDGE_BASE", "知识库");
        FEEDBACK_TYPE_LABELS.put("PRICING", "定价相关");
        FEEDBACK_TYPE_LABELS.put("OTHER", "其他");
    }

    /**
     * 提交反馈
     */
    public MerchantFeedback submitFeedback(MerchantFeedbackRequest request) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        Long userId = TenantContextHolder.getUserId();

        // 参数校验
        if (request.getFeedbackType() == null || !VALID_FEEDBACK_TYPES.contains(request.getFeedbackType())) {
            throw new IllegalArgumentException("无效的反馈类型: " + request.getFeedbackType());
        }
        if (request.getRating() == null || request.getRating() < 1 || request.getRating() > 5) {
            throw new IllegalArgumentException("评分必须在 1-5 之间");
        }
        if (request.getContent() == null || request.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("反馈内容不能为空");
        }

        MerchantFeedback feedback = new MerchantFeedback();
        feedback.setTenantId(tenantId);
        feedback.setShopId(shopId);
        feedback.setUserId(userId);
        feedback.setFeedbackType(request.getFeedbackType());
        feedback.setRating(request.getRating());
        feedback.setContent(request.getContent().trim());
        feedback.setContactInfo(request.getContactInfo());
        feedback.setStatus("PENDING");
        feedback.setCreatedAt(LocalDateTime.now());
        feedback.setUpdatedAt(LocalDateTime.now());

        merchantFeedbackMapper.insert(feedback);
        log.info("商户反馈已提交: tenantId={}, feedbackId={}", tenantId, feedback.getId());
        return feedback;
    }

    /**
     * 获取反馈列表（分页）
     */
    public Page<MerchantFeedback> getFeedbackList(int page, int size, String status, String feedbackType) {
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        Page<MerchantFeedback> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<MerchantFeedback> qw = new LambdaQueryWrapper<>();

        if (tenantId != null) {
            qw.eq(MerchantFeedback::getTenantId, tenantId);
        }
        if (shopId != null) {
            qw.eq(MerchantFeedback::getShopId, shopId);
        }
        if (status != null && !status.isEmpty()) {
            qw.eq(MerchantFeedback::getStatus, status);
        }
        if (feedbackType != null && !feedbackType.isEmpty()) {
            qw.eq(MerchantFeedback::getFeedbackType, feedbackType);
        }
        qw.orderByDesc(MerchantFeedback::getCreatedAt);

        return merchantFeedbackMapper.selectPage(pageParam, qw);
    }

    /**
     * 获取反馈类型列表
     */
    public List<Map<String, String>> getFeedbackTypes() {
        return VALID_FEEDBACK_TYPES.stream().map(type -> {
            Map<String, String> item = new HashMap<>();
            item.put("value", type);
            item.put("label", FEEDBACK_TYPE_LABELS.getOrDefault(type, type));
            return item;
        }).toList();
    }
}
