package com.ecommerce.agent.a2a.controller;

import com.ecommerce.agent.a2a.security.A2aAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/**
 * Agent Card 控制器。
 * 暴露 GET /.well-known/agent.json，供外部 Agent 发现能力。
 */
@RestController
@RequiredArgsConstructor
public class A2aAgentCardController {

    private final A2aAuthService authService;

    @GetMapping("/.well-known/agent.json")
    public Map<String, Object> getAgentCard() {
        Map<String, Object> card = new LinkedHashMap<>();
        card.put("name", "Ecommerce Agent Platform");
        card.put("description", "AI-powered ecommerce assistant for product recommendation, order query, logistics, after-sale support and knowledge QA.");
        card.put("version", "1.0.0");
        card.put("url", "/a2a");

        // capabilities
        Map<String, Object> capabilities = new LinkedHashMap<>();
        capabilities.put("streaming", false);
        capabilities.put("taskManagement", true);
        card.put("capabilities", capabilities);

        // skills
        List<Map<String, String>> skills = new ArrayList<>();
        addSkill(skills, "ecommerce.product_recommendation", "商品推荐", "根据用户需求推荐和对比商品");
        addSkill(skills, "ecommerce.order_query", "订单查询", "查询订单状态和订单详情（只读）");
        addSkill(skills, "ecommerce.logistics_query", "物流查询", "查询物流状态和轨迹");
        addSkill(skills, "ecommerce.after_sale_consult", "售后咨询", "售后政策咨询和售后进度查询（仅建议）");
        addSkill(skills, "ecommerce.knowledge_qa", "知识库问答", "基于店铺知识库回答问题并返回来源");
        addSkill(skills, "ecommerce.marketing_copy", "营销文案", "生成商品标题、详情页文案、促销文案");
        card.put("skills", skills);

        card.put("inputModes", List.of("text"));
        card.put("outputModes", List.of("text", "json"));

        return card;
    }

    private void addSkill(List<Map<String, String>> skills, String id, String name, String description) {
        Map<String, String> skill = new LinkedHashMap<>();
        skill.put("id", id);
        skill.put("name", name);
        skill.put("description", description);
        skills.add(skill);
    }
}
