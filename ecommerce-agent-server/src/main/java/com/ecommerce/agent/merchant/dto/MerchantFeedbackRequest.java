package com.ecommerce.agent.merchant.dto;

import lombok.Data;

/**
 * 商户反馈提交请求 DTO
 */
@Data
public class MerchantFeedbackRequest {

    /**
     * 反馈类型：ANSWER_QUALITY/MISSING_FEATURE/PRODUCT_IMPORT/KNOWLEDGE_BASE/PRICING/OTHER
     */
    private String feedbackType;

    /**
     * 评分：1-5
     */
    private Integer rating;

    /**
     * 反馈内容
     */
    private String content;

    /**
     * 联系方式（可选）
     */
    private String contactInfo;
}
