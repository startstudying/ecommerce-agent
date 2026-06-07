package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.dto.response.LogisticsResponse;
import com.ecommerce.agent.entity.LogisticsTrace;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.LogisticsService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 物流工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LogisticsTool {

    private final LogisticsService logisticsService;

    /**
     * 查询订单物流信息
     */
    @Tool("查询订单的物流信息，参数：orderId-订单ID")
    public String getLogisticsInfo(Long orderId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            LogisticsResponse logistics = logisticsService.getLogisticsInfo(orderId);
            if (logistics == null) {
                return "该订单暂无物流信息";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("物流信息:\n");
            sb.append("快递公司: ").append(logistics.getCompanyName()).append("\n");
            sb.append("运单号码: ").append(logistics.getTrackingNo()).append("\n");
            sb.append("物流状态: ").append(logistics.getStatusDesc()).append("\n");

            List<LogisticsTrace> traces = logistics.getTraces();
            if (traces != null && !traces.isEmpty()) {
                sb.append("\n物流轨迹:\n");
                traces.forEach(trace -> {
                    sb.append("[").append(trace.getTraceTime()).append("] ")
                      .append(trace.getTraceContent());
                    if (trace.getLocation() != null) {
                        sb.append(" (").append(trace.getLocation()).append(")");
                    }
                    sb.append("\n");
                });
            }

            if (logistics.getEstimatedDeliveryTime() != null) {
                sb.append("\n预计送达: ").append(logistics.getEstimatedDeliveryTime());
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("Get logistics info failed: orderId={}", orderId, e);
            return "查询物流失败: " + e.getMessage();
        }
    }

    /**
     * 根据快递单号查询物流
     */
    @Tool("根据快递公司和单号查询物流，参数：companyCode-快递公司代码(SF/JD/ZTO等)，trackingNo-快递单号")
    public String getLogisticsByTrackingNo(String companyCode, String trackingNo) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            LogisticsResponse logistics = logisticsService.getLogisticsByTrackingNo(companyCode, trackingNo);
            if (logistics == null) {
                return "未找到该物流单号的信息";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("物流信息:\n");
            sb.append("快递公司: ").append(logistics.getCompanyName()).append("\n");
            sb.append("运单号码: ").append(logistics.getTrackingNo()).append("\n");
            sb.append("物流状态: ").append(logistics.getStatusDesc()).append("\n");

            List<LogisticsTrace> traces = logistics.getTraces();
            if (traces != null && !traces.isEmpty()) {
                sb.append("\n物流轨迹:\n");
                traces.forEach(trace -> {
                    sb.append("[").append(trace.getTraceTime()).append("] ")
                      .append(trace.getTraceContent());
                    if (trace.getLocation() != null) {
                        sb.append(" (").append(trace.getLocation()).append(")");
                    }
                    sb.append("\n");
                });
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("Get logistics by tracking no failed", e);
            return "查询物流失败: " + e.getMessage();
        }
    }

    /**
     * 获取支持查询的快递公司列表
     */
    public String getSupportedCompanies() {
        return "支持的快递公司:\n" +
               "SF - 顺丰速运\n" +
               "JD - 京东物流\n" +
               "ZTO - 中通快递\n" +
               "YTO - 圆通速递\n" +
               "YUNDA - 韵达快递";
    }
}
