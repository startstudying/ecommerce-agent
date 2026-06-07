package com.ecommerce.agent.merchant.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.agent.entity.LeadForm;
import com.ecommerce.agent.mapper.LeadFormMapper;
import com.ecommerce.agent.merchant.dto.ConvertLeadRequest;
import com.ecommerce.agent.merchant.dto.LeadFormRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 销售线索服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeadFormService {

    private final LeadFormMapper leadFormMapper;

    private static final List<String> VALID_SOURCES = Arrays.asList("website", "referral", "ad", "other");

    /**
     * 提交销售线索（公开接口，无需登录）
     */
    public LeadForm submitLead(LeadFormRequest request) {
        if (request.getCompanyName() == null || request.getCompanyName().isBlank()) {
            throw new IllegalArgumentException("公司名称不能为空");
        }
        if (request.getContactName() == null || request.getContactName().isBlank()) {
            throw new IllegalArgumentException("联系人不能为空");
        }
        if (request.getContactPhone() == null || request.getContactPhone().isBlank()) {
            throw new IllegalArgumentException("联系电话不能为空");
        }

        LeadForm lead = new LeadForm();
        lead.setCompanyName(request.getCompanyName().trim());
        lead.setContactName(request.getContactName().trim());
        lead.setContactPhone(request.getContactPhone().trim());
        lead.setContactEmail(request.getContactEmail());
        lead.setIndustry(request.getIndustry());
        lead.setMonthlyOrders(request.getMonthlyOrders());
        lead.setCurrentSolution(request.getCurrentSolution());
        lead.setSource(request.getSource() != null && VALID_SOURCES.contains(request.getSource())
                ? request.getSource() : "website");
        lead.setStatus(0); // 待处理
        lead.setCreatedAt(LocalDateTime.now());
        lead.setUpdatedAt(LocalDateTime.now());

        leadFormMapper.insert(lead);
        log.info("销售线索已提交: id={}, company={}", lead.getId(), lead.getCompanyName());
        return lead;
    }

    /**
     * 获取线索列表（分页，管理员接口）
     */
    public Page<LeadForm> getLeadList(int page, int size, Integer status) {
        Page<LeadForm> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<LeadForm> qw = new LambdaQueryWrapper<>();
        if (status != null) {
            qw.eq(LeadForm::getStatus, status);
        }
        qw.orderByDesc(LeadForm::getCreatedAt);
        return leadFormMapper.selectPage(pageParam, qw);
    }

    /**
     * 更新线索状态
     */
    public void updateLeadStatus(Long id, Integer status) {
        LeadForm lead = leadFormMapper.selectById(id);
        if (lead == null) {
            throw new IllegalArgumentException("线索不存在: " + id);
        }
        lead.setStatus(status);
        lead.setUpdatedAt(LocalDateTime.now());
        leadFormMapper.updateById(lead);
        log.info("线索状态已更新: id={}, status={}", id, status);
    }

    /**
     * 线索转试用
     */
    public LeadForm convertLead(Long id, ConvertLeadRequest request) {
        LeadForm lead = leadFormMapper.selectById(id);
        if (lead == null) {
            throw new IllegalArgumentException("线索不存在: " + id);
        }
        if (lead.getStatus() >= 2) {
            throw new IllegalArgumentException("该线索已转试用或已关闭");
        }
        lead.setStatus(2); // 已转试用
        lead.setUpdatedAt(LocalDateTime.now());
        // tenantId 将在实际创建租户后由管理员回填
        leadFormMapper.updateById(lead);
        log.info("线索已转试用: id={}, company={}", id, lead.getCompanyName());
        return lead;
    }
}
