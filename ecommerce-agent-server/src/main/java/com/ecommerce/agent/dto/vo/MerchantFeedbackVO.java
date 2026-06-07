package com.ecommerce.agent.dto.vo;

import com.ecommerce.agent.entity.MerchantFeedback;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 商户反馈 VO — 对外展示，隐藏内部字段
 */
@Data
public class MerchantFeedbackVO {

    private Long id;
    private String feedbackType;
    private Integer rating;
    private String content;
    private String contactInfo;
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;

    public static MerchantFeedbackVO from(MerchantFeedback e) {
        MerchantFeedbackVO vo = new MerchantFeedbackVO();
        vo.setId(e.getId());
        vo.setFeedbackType(e.getFeedbackType());
        vo.setRating(e.getRating());
        vo.setContent(e.getContent());
        vo.setContactInfo(e.getContactInfo());
        vo.setStatus(e.getStatus());
        vo.setCreatedAt(e.getCreatedAt());
        vo.setUpdatedAt(e.getUpdatedAt());
        return vo;
    }
}
