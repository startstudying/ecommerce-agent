package com.ecommerce.agent.skill.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.skill.dto.SkillRunLogQuery;
import com.ecommerce.agent.skill.entity.AiSkillRunLog;
import com.ecommerce.agent.skill.mapper.AiSkillRunLogMapper;
import com.ecommerce.agent.skill.service.SkillLogService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillLogServiceImpl implements SkillLogService {

    private final AiSkillRunLogMapper logMapper;

    @Override
    public void saveLog(AiSkillRunLog log) {
        logMapper.insert(log);
    }

    @Override
    public List<AiSkillRunLog> queryLogs(SkillRunLogQuery query) {
        LambdaQueryWrapper<AiSkillRunLog> wrapper = new LambdaQueryWrapper<>();

        // 按 tenant_id 过滤：优先使用查询参数中的 tenantId，否则从上下文获取
        Long tenantId = query.getTenantId() != null ? query.getTenantId() : TenantContextHolder.getTenantId();
        if (tenantId != null) {
            wrapper.eq(AiSkillRunLog::getTenantId, tenantId);
        }

        if (query.getSkillCode() != null && !query.getSkillCode().isEmpty()) {
            wrapper.eq(AiSkillRunLog::getSkillCode, query.getSkillCode());
        }
        if (query.getStatus() != null) {
            wrapper.eq(AiSkillRunLog::getStatus, query.getStatus());
        }
        if (query.getStartTime() != null) {
            wrapper.ge(AiSkillRunLog::getCreatedAt, query.getStartTime());
        }
        if (query.getEndTime() != null) {
            wrapper.le(AiSkillRunLog::getCreatedAt, query.getEndTime());
        }
        wrapper.orderByDesc(AiSkillRunLog::getCreatedAt);

        int page = query.getPage() != null && query.getPage() > 0 ? query.getPage() : 1;
        int size = query.getSize() != null && query.getSize() > 0 ? query.getSize() : 20;
        wrapper.last("LIMIT " + ((page - 1) * size) + ", " + size);

        return logMapper.selectList(wrapper);
    }

    @Override
    public AiSkillRunLog getLogByRequestId(String requestId) {
        LambdaQueryWrapper<AiSkillRunLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiSkillRunLog::getRequestId, requestId);
        return logMapper.selectOne(wrapper);
    }
}
