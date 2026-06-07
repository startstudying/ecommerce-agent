package com.ecommerce.agent.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.skill.dto.SkillDefinitionResponse;
import com.ecommerce.agent.skill.entity.AiSkillDefinition;
import com.ecommerce.agent.skill.handler.SkillHandler;
import com.ecommerce.agent.skill.mapper.AiSkillDefinitionMapper;
import com.ecommerce.agent.skill.service.SkillRegistryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkillRegistryServiceImpl implements SkillRegistryService {

    private final AiSkillDefinitionMapper definitionMapper;
    private final Map<String, SkillHandler> handlerRegistry = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        initBuiltinSkills();
    }

    @Override
    public void registerHandler(SkillHandler handler) {
        handlerRegistry.put(handler.getSkillCode(), handler);
        log.info("Registered skill handler: {} - {}", handler.getSkillCode(), handler.getSkillName());
    }

    @Override
    public SkillHandler getHandler(String skillCode) {
        return handlerRegistry.get(skillCode);
    }

    @Override
    public List<SkillDefinitionResponse> listSkills(String category) {
        LambdaQueryWrapper<AiSkillDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiSkillDefinition::getStatus, 1);
        if (category != null && !category.isEmpty()) {
            wrapper.eq(AiSkillDefinition::getCategory, category);
        }
        wrapper.orderByAsc(AiSkillDefinition::getSortOrder);
        List<AiSkillDefinition> definitions = definitionMapper.selectList(wrapper);
        return convertToResponseList(definitions);
    }

    @Override
    public List<SkillDefinitionResponse> listAllSkills() {
        return listSkills(null);
    }

    @Override
    public SkillDefinitionResponse getSkillDetail(String skillCode) {
        LambdaQueryWrapper<AiSkillDefinition> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiSkillDefinition::getSkillCode, skillCode);
        AiSkillDefinition definition = definitionMapper.selectOne(wrapper);
        if (definition == null) {
            return null;
        }
        return convertToResponse(definition);
    }

    private void initBuiltinSkills() {
        String[][] builtins = {
                {"PRODUCT_TITLE", "Product Title Generation", "PRODUCT", "LOW",
                        "You are an expert e-commerce product title writer. Generate catchy, SEO-optimized product titles."},
                {"PRODUCT_DETAIL", "Product Detail Generation", "PRODUCT", "LOW",
                        "You are an expert e-commerce copywriter. Generate compelling product descriptions and details."},
                {"CUSTOMER_SERVICE_REPLY", "Customer Service Reply", "SERVICE", "LOW",
                        "You are a professional customer service representative. Provide helpful and polite responses."},
                {"AFTER_SALE_REVIEW", "After-Sale Review Advice", "ORDER", "HIGH",
                        "You are an after-sale review assistant. Analyze after-sale applications and provide advice.\n[IMPORTANT] This is AI advice only. Please have a human review before making decisions."},
                {"ORDER_RISK_ANALYSIS", "Order Risk Analysis", "ORDER", "HIGH",
                        "You are an order risk control assistant. Analyze order risks.\n[IMPORTANT] This is AI analysis only and not the final determination."},
                {"NEGATIVE_REVIEW_REPLY", "Negative Review Reply", "SERVICE", "MEDIUM",
                        "You are a customer service expert. Craft professional and empathetic responses to negative reviews."},
                {"MARKETING_COPY", "Marketing Copy Generation", "MARKETING", "LOW",
                        "You are a marketing copywriter. Create engaging marketing content and promotional copy."},
                {"SESSION_SUMMARY", "Chat Session Summary", "ANALYSIS", "LOW",
                        "You are a conversation analyst. Summarize chat sessions and extract key insights."}
        };

        for (String[] builtin : builtins) {
            LambdaQueryWrapper<AiSkillDefinition> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(AiSkillDefinition::getSkillCode, builtin[0]);
            if (definitionMapper.selectCount(wrapper) == 0) {
                AiSkillDefinition def = new AiSkillDefinition();
                def.setSkillCode(builtin[0]);
                def.setSkillName(builtin[1]);
                def.setCategory(builtin[2]);
                def.setRiskLevel(builtin[3]);
                def.setSystemPrompt(builtin[4]);
                def.setDescription(builtin[4]);
                def.setIsBuiltin(1);
                def.setStatus(1);
                def.setMaxTokens(2048);
                def.setSortOrder(0);
                definitionMapper.insert(def);
                log.info("Initialized builtin skill: {}", builtin[0]);
            }
        }
    }

    private List<SkillDefinitionResponse> convertToResponseList(List<AiSkillDefinition> definitions) {
        List<SkillDefinitionResponse> responses = new ArrayList<>();
        for (AiSkillDefinition def : definitions) {
            responses.add(convertToResponse(def));
        }
        return responses;
    }

    private SkillDefinitionResponse convertToResponse(AiSkillDefinition def) {
        SkillDefinitionResponse resp = new SkillDefinitionResponse();
        resp.setId(def.getId());
        resp.setSkillCode(def.getSkillCode());
        resp.setSkillName(def.getSkillName());
        resp.setDescription(def.getDescription());
        resp.setCategory(def.getCategory());
        resp.setCategoryLabel(getCategoryLabel(def.getCategory()));
        resp.setRiskLevel(def.getRiskLevel());
        resp.setRiskLevelLabel(getRiskLevelLabel(def.getRiskLevel()));
        resp.setInputSchema(def.getInputSchema());
        resp.setOutputSchema(def.getOutputSchema());
        resp.setMaxTokens(def.getMaxTokens());
        resp.setTemperature(def.getTemperature());
        resp.setTimeoutSeconds(def.getTimeoutSeconds());
        resp.setStatus(def.getStatus());
        resp.setSortOrder(def.getSortOrder());
        resp.setCreatedAt(def.getCreatedAt());
        return resp;
    }

    private String getCategoryLabel(String category) {
        if (category == null) return "";
        switch (category) {
            case "PRODUCT": return "Product";
            case "SERVICE": return "Service";
            case "ORDER": return "Order";
            case "MARKETING": return "Marketing";
            case "ANALYSIS": return "Analysis";
            default: return category;
        }
    }

    private String getRiskLevelLabel(String riskLevel) {
        if (riskLevel == null) return "";
        switch (riskLevel) {
            case "LOW": return "Low Risk";
            case "MEDIUM": return "Medium Risk";
            case "HIGH": return "High Risk";
            default: return riskLevel;
        }
    }
}
