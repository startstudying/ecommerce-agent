package com.ecommerce.agent.billing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.billing.dto.PackagePlanDTO;
import com.ecommerce.agent.billing.entity.PackagePlan;
import com.ecommerce.agent.billing.mapper.PackagePlanMapper;
import com.ecommerce.agent.billing.service.PackagePlanService;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 套餐服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PackagePlanServiceImpl extends ServiceImpl<PackagePlanMapper, PackagePlan> implements PackagePlanService {

    private final ObjectMapper objectMapper;

    @Override
    public List<PackagePlanDTO> getPublicPlans() {
        List<PackagePlan> plans = baseMapper.selectPublicPlans();
        return plans.stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }

    @Override
    public PackagePlan getByCode(String planCode) {
        return baseMapper.selectByCode(planCode);
    }

    @Override
    public void initDefaultPlans() {
        // 检查是否已有套餐
        long count = count();
        if (count > 0) {
            log.info("Default plans already exist, skip initialization");
            return;
        }

        // 基础版
        PackagePlan basic = new PackagePlan();
        basic.setPlanCode("BASIC");
        basic.setPlanName("基础版");
        basic.setPlanType(1);
        basic.setDescription("适合初创电商店铺");
        basic.setPriceMonthly(new java.math.BigDecimal("99.00"));
        basic.setPriceYearly(new java.math.BigDecimal("999.00"));
        basic.setMaxAgentChats(1000);
        basic.setMaxTokens(1000000L);
        basic.setMaxShops(1);
        basic.setMaxStaff(3);
        basic.setMaxProducts(100);
        basic.setMaxStorageGb(10);
        basic.setSupportLevel("COMMUNITY");
        basic.setStatus(1);
        basic.setIsPublic(1);
        basic.setSortOrder(1);
        save(basic);

        // 专业版
        PackagePlan pro = new PackagePlan();
        pro.setPlanCode("PROFESSIONAL");
        pro.setPlanName("专业版");
        pro.setPlanType(2);
        pro.setDescription("适合成长期电商");
        pro.setPriceMonthly(new java.math.BigDecimal("299.00"));
        pro.setPriceYearly(new java.math.BigDecimal("2999.00"));
        pro.setMaxAgentChats(10000);
        pro.setMaxTokens(10000000L);
        pro.setMaxShops(3);
        pro.setMaxStaff(10);
        pro.setMaxProducts(1000);
        pro.setMaxStorageGb(100);
        pro.setSupportLevel("STANDARD");
        pro.setStatus(1);
        pro.setIsPublic(1);
        pro.setSortOrder(2);
        save(pro);

        // 企业版
        PackagePlan enterprise = new PackagePlan();
        enterprise.setPlanCode("ENTERPRISE");
        enterprise.setPlanName("企业版");
        enterprise.setPlanType(3);
        enterprise.setDescription("适合大型电商企业");
        enterprise.setPriceMonthly(new java.math.BigDecimal("999.00"));
        enterprise.setPriceYearly(new java.math.BigDecimal("9999.00"));
        enterprise.setMaxAgentChats(100000);
        enterprise.setMaxTokens(100000000L);
        enterprise.setMaxShops(10);
        enterprise.setMaxStaff(50);
        enterprise.setMaxProducts(10000);
        enterprise.setMaxStorageGb(1000);
        enterprise.setSupportLevel("ENTERPRISE");
        enterprise.setStatus(1);
        enterprise.setIsPublic(1);
        enterprise.setSortOrder(3);
        save(enterprise);

        log.info("Initialized {} default plans", 3);
    }

    /**
     * 转换为 DTO
     */
    private PackagePlanDTO toDTO(PackagePlan plan) {
        PackagePlanDTO dto = new PackagePlanDTO();
        dto.setId(plan.getId());
        dto.setPlanCode(plan.getPlanCode());
        dto.setPlanName(plan.getPlanName());
        dto.setPlanType(plan.getPlanType());
        dto.setDescription(plan.getDescription());
        dto.setPriceMonthly(plan.getPriceMonthly());
        dto.setPriceYearly(plan.getPriceYearly());
        dto.setMaxAgentChats(plan.getMaxAgentChats());
        dto.setMaxTokens(plan.getMaxTokens());
        dto.setMaxShops(plan.getMaxShops());
        dto.setMaxStaff(plan.getMaxStaff());
        dto.setMaxProducts(plan.getMaxProducts());
        dto.setSupportLevel(plan.getSupportLevel());
        dto.setRecommended("PROFESSIONAL".equals(plan.getPlanCode()));

        // 解析 JSON 字段
        try {
            if (plan.getFeatures() != null) {
                dto.setFeatures(objectMapper.readValue(plan.getFeatures(), Object.class));
            }
            if (plan.getAllowedTools() != null) {
                dto.setAllowedTools(objectMapper.readValue(plan.getAllowedTools(), Object.class));
            }
        } catch (JsonProcessingException e) {
            log.warn("Failed to parse plan features", e);
        }

        return dto;
    }
}
