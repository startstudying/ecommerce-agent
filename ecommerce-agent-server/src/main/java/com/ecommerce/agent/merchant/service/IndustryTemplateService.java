package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.entity.IndustryTemplate;
import com.ecommerce.agent.mapper.IndustryTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 行业模板服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IndustryTemplateService {

    private final IndustryTemplateMapper industryTemplateMapper;

    /**
     * 获取所有活跃的行业模板
     */
    public List<IndustryTemplate> listActiveTemplates() {
        return industryTemplateMapper.selectList(
                new LambdaQueryWrapper<IndustryTemplate>()
                        .eq(IndustryTemplate::getIsActive, true)
                        .orderByAsc(IndustryTemplate::getId)
        );
    }

    /**
     * 根据行业编码获取模板
     */
    public IndustryTemplate getByCode(String industryCode) {
        return industryTemplateMapper.selectOne(
                new LambdaQueryWrapper<IndustryTemplate>()
                        .eq(IndustryTemplate::getIndustryCode, industryCode)
                        .eq(IndustryTemplate::getIsActive, true)
        );
    }

    /**
     * 根据ID获取模板
     */
    public IndustryTemplate getById(Long id) {
        return industryTemplateMapper.selectById(id);
    }

    /**
     * 一键应用模板到商户（返回模板数据供前端使用）
     */
    public IndustryTemplate applyTemplate(String industryCode) {
        IndustryTemplate template = getByCode(industryCode);
        if (template == null) {
            throw new IllegalArgumentException("行业模板不存在: " + industryCode);
        }
        log.info("行业模板已应用: code={}", industryCode);
        return template;
    }
}
