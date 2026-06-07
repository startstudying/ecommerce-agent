package com.ecommerce.agent.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.skill.dto.SkillFeedbackRequest;
import com.ecommerce.agent.skill.entity.AiSkillFeedback;
import com.ecommerce.agent.skill.mapper.AiSkillFeedbackMapper;
import com.ecommerce.agent.skill.service.SkillFeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillFeedbackServiceImpl implements SkillFeedbackService {

    private final AiSkillFeedbackMapper feedbackMapper;

    @Override
    public void submitFeedback(SkillFeedbackRequest request) {
        AiSkillFeedback feedback = new AiSkillFeedback();
        feedback.setLogId(request.getLogId());
        feedback.setSkillCode(request.getSkillCode());
        feedback.setRating(request.getRating());
        feedback.setFeedbackType(request.getFeedbackType());
        feedback.setComment(request.getComment());
        feedback.setCreatedAt(LocalDateTime.now());
        feedbackMapper.insert(feedback);
    }

    @Override
    public List<AiSkillFeedback> getFeedbackBySkillCode(String skillCode) {
        LambdaQueryWrapper<AiSkillFeedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiSkillFeedback::getSkillCode, skillCode);
        wrapper.orderByDesc(AiSkillFeedback::getCreatedAt);
        return feedbackMapper.selectList(wrapper);
    }
}
