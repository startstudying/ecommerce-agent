package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.dto.response.LogisticsResponse;
import com.ecommerce.agent.entity.Logistics;
import com.ecommerce.agent.entity.LogisticsTrace;
import com.ecommerce.agent.entity.SalesOrder;
import com.ecommerce.agent.mapper.LogisticsMapper;
import com.ecommerce.agent.mapper.LogisticsTraceMapper;
import com.ecommerce.agent.mapper.SalesOrderMapper;
import com.ecommerce.agent.security.SensitiveMaskUtil;
import com.ecommerce.agent.service.LogisticsService;
import com.ecommerce.agent.tenant.context.TenantContextHolder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 物流服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsServiceImpl implements LogisticsService {

    private final LogisticsMapper logisticsMapper;
    private final LogisticsTraceMapper logisticsTraceMapper;
    private final SalesOrderMapper orderMapper;

    @Override
    public LogisticsResponse getLogisticsInfo(Long orderId) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "订单不存在");
        }
        // 租户隔离校验
        verifyTenantAccess(order.getTenantId(), order.getShopId());

        // 未发货
        if (order.getLogisticsStatus() == 0) {
            LogisticsResponse response = new LogisticsResponse();
            response.setOrderId(orderId);
            response.setOrderNo(order.getOrderNo());
            response.setStatus("WAITING_SHIP");
            response.setStatusDesc("待发货");
            response.setTraces(new ArrayList<>());
            return response;
        }

        // 查询物流信息
        LambdaQueryWrapper<Logistics> wrapper = new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getOrderId, orderId);
        applyTenantFilter(wrapper);
        Logistics logistics = logisticsMapper.selectOne(wrapper);

        if (logistics == null) {
            LogisticsResponse response = new LogisticsResponse();
            response.setOrderId(orderId);
            response.setOrderNo(order.getOrderNo());
            response.setStatus("WAITING_SHIP");
            response.setStatusDesc("待发货");
            response.setTraces(new ArrayList<>());
            return response;
        }

        return convertToResponse(logistics, order);
    }

    @Override
    public LogisticsResponse getLogisticsByTrackingNo(String companyCode, String trackingNo) {
        LambdaQueryWrapper<Logistics> wrapper = new LambdaQueryWrapper<Logistics>()
                .eq(Logistics::getCompanyCode, companyCode)
                .eq(Logistics::getTrackingNo, trackingNo);
        applyTenantFilter(wrapper);
        Logistics logistics = logisticsMapper.selectOne(wrapper);

        if (logistics == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "物流信息不存在");
        }

        SalesOrder order = orderMapper.selectById(logistics.getOrderId());
        if (order != null) {
            verifyTenantAccess(order.getTenantId(), order.getShopId());
        }
        return convertToResponse(logistics, order);
    }

    @Override
    public boolean createLogistics(Long orderId, String companyCode, String trackingNo) {
        SalesOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            return false;
        }
        verifyTenantAccess(order.getTenantId(), order.getShopId());

        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();

        // 创建物流记录
        Logistics logistics = new Logistics();
        logistics.setTenantId(tenantId);
        logistics.setShopId(shopId);
        logistics.setOrderId(orderId);
        logistics.setCompanyCode(companyCode);
        logistics.setCompanyName(getCompanyName(companyCode));
        logistics.setTrackingNo(trackingNo);
        logistics.setLogisticsStatus(1); // 1-运输中
        logistics.setSenderName("电商发货中心");
        logistics.setSenderPhone("400-xxx-xxxx");
        logistics.setReceiverName(order.getReceiverName());
        logistics.setReceiverPhone(order.getReceiverPhone());
        logistics.setCreatedAt(LocalDateTime.now());
        logistics.setUpdatedAt(LocalDateTime.now());

        logisticsMapper.insert(logistics);

        // 添加初始物流轨迹
        LogisticsTrace trace = new LogisticsTrace();
        trace.setTenantId(tenantId);
        trace.setShopId(shopId);
        trace.setLogisticsId(logistics.getId());
        trace.setTraceTime(LocalDateTime.now());
        trace.setTraceContent("商品已从仓库发出，准备送往目的地");
        trace.setLocation("发货仓库");
        trace.setCreatedAt(LocalDateTime.now());
        logisticsTraceMapper.insert(trace);

        // 更新订单物流状态
        orderMapper.update(null,
                new LambdaUpdateWrapper<SalesOrder>()
                        .eq(SalesOrder::getId, orderId)
                        .set(SalesOrder::getLogisticsStatus, 2) // 2-已发货
                        .set(SalesOrder::getShippedAt, LocalDateTime.now())
                        .set(SalesOrder::getUpdatedAt, LocalDateTime.now()));

        log.info("Created logistics: orderId={}, trackingNo={}", orderId, trackingNo);
        return true;
    }

    @Override
    public LogisticsResponse mockCreateLogistics(Long orderId) {
        // Mock生成物流单号
        String trackingNo = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        createLogistics(orderId, "SF", trackingNo);
        return getLogisticsInfo(orderId);
    }

    /**
     * 应用租户过滤条件到查询wrapper
     */
    private void applyTenantFilter(LambdaQueryWrapper<Logistics> wrapper) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId != null) {
            wrapper.eq(Logistics::getTenantId, tenantId);
        }
        if (shopId != null) {
            wrapper.eq(Logistics::getShopId, shopId);
        }
    }

    /**
     * 验证租户访问权限
     */
    private void verifyTenantAccess(Long entityTenantId, Long entityShopId) {
        if (TenantContextHolder.isPlatformAdmin()) {
            return;
        }
        Long tenantId = TenantContextHolder.getTenantId();
        Long shopId = TenantContextHolder.getShopId();
        if (tenantId == null) {
            return; // 过渡期间兼容
        }
        if (entityTenantId != null && !tenantId.equals(entityTenantId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该租户数据");
        }
        if (shopId != null && entityShopId != null && !shopId.equals(entityShopId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问该店铺数据");
        }
    }

    private LogisticsResponse convertToResponse(Logistics logistics, SalesOrder order) {
        LogisticsResponse response = new LogisticsResponse();
        BeanUtils.copyProperties(logistics, response);
        response.setLogisticsId(logistics.getId());
        if (order != null) {
            response.setOrderId(order.getId());
            response.setOrderNo(order.getOrderNo());
        }

        // 脱敏处理
        response.setReceiverPhone(SensitiveMaskUtil.maskPhone(logistics.getReceiverPhone()));
        response.setReceiverAddress(SensitiveMaskUtil.maskAddress(logistics.getReceiverAddress()));

        // 状态描述
        response.setStatusDesc(getLogisticsStatusDesc(logistics.getLogisticsStatus()));

        // 查询物流轨迹
        LambdaQueryWrapper<LogisticsTrace> traceWrapper = new LambdaQueryWrapper<LogisticsTrace>()
                .eq(LogisticsTrace::getLogisticsId, logistics.getId())
                .orderByDesc(LogisticsTrace::getTraceTime);
        if (!TenantContextHolder.isPlatformAdmin()) {
            Long tenantId = TenantContextHolder.getTenantId();
            Long shopId = TenantContextHolder.getShopId();
            if (tenantId != null) {
                traceWrapper.eq(LogisticsTrace::getTenantId, tenantId);
            }
            if (shopId != null) {
                traceWrapper.eq(LogisticsTrace::getShopId, shopId);
            }
        }
        List<LogisticsTrace> traces = logisticsTraceMapper.selectList(traceWrapper);
        response.setTraces(traces);

        return response;
    }

    private String getCompanyName(String companyCode) {
        return switch (companyCode) {
            case "SF" -> "顺丰速运";
            case "JD" -> "京东物流";
            case "ZTO" -> "中通快递";
            case "YTO" -> "圆通速递";
            case "YUNDA" -> "韵达快递";
            default -> "未知快递";
        };
    }

    private String getLogisticsStatusDesc(Integer status) {
        if (status == null) return "未知";
        return switch (status) {
            case 0 -> "未发货";
            case 1 -> "运输中";
            case 2 -> "派送中";
            case 3 -> "已签收";
            case 4 -> "异常";
            default -> "未知";
        };
    }
}
