package com.ecommerce.agent.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.agent.entity.SystemAlert;
import com.ecommerce.agent.mapper.SystemAlertMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统告警服务
 */
@Slf4j
@Service
public class SystemAlertService extends ServiceImpl<SystemAlertMapper, SystemAlert> {

    /**
     * 创建告警
     */
    public SystemAlert createAlert(String alertType, String level, String title, String content) {
        SystemAlert alert = new SystemAlert();
        alert.setAlertType(alertType);
        alert.setLevel(level);
        alert.setTitle(title);
        alert.setContent(content);
        alert.setStatus("ACTIVE");
        alert.setCreatedAt(LocalDateTime.now());
        save(alert);
        log.warn("[ALERT] {} [{}] {}", level, alertType, title);
        return alert;
    }

    /**
     * 查询活跃告警
     */
    public List<SystemAlert> listActiveAlerts() {
        return list(new LambdaQueryWrapper<SystemAlert>()
                .eq(SystemAlert::getStatus, "ACTIVE")
                .orderByDesc(SystemAlert::getCreatedAt));
    }

    /**
     * 查询所有告警（分页）
     */
    public List<SystemAlert> listAllAlerts(String status, String level) {
        LambdaQueryWrapper<SystemAlert> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) {
            wrapper.eq(SystemAlert::getStatus, status);
        }
        if (level != null && !level.isEmpty()) {
            wrapper.eq(SystemAlert::getLevel, level);
        }
        wrapper.orderByDesc(SystemAlert::getCreatedAt);
        return list(wrapper);
    }

    /**
     * 处理告警
     */
    public boolean handleAlert(Long id, String status, String handledBy) {
        SystemAlert alert = getById(id);
        if (alert == null) {
            return false;
        }
        alert.setStatus(status);
        alert.setHandledAt(LocalDateTime.now());
        alert.setHandledBy(handledBy);
        return updateById(alert);
    }

    /**
     * 统计活跃告警数
     */
    public long countActiveAlerts() {
        return count(new LambdaQueryWrapper<SystemAlert>()
                .eq(SystemAlert::getStatus, "ACTIVE"));
    }
}
