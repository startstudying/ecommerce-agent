package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.dto.response.AfterSaleResponse;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.AfterSaleService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 售后工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AfterSaleTool {

    private final AfterSaleService afterSaleService;

    /**
     * 申请退款（未发货订单）
     */
    @Tool("申请退款（仅适用于未发货订单），参数：orderItemId-订单商品ID，reason-退款原因")
    public String applyRefund(Long orderItemId, String reason) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            if (reason == null || reason.isEmpty()) {
                return "请填写退款原因";
            }

            AfterSaleResponse afterSale = afterSaleService.applyRefund(userId, orderItemId, reason);

            StringBuilder sb = new StringBuilder();
            sb.append("退款申请已提交！\n");
            sb.append("售后单号: ").append(afterSale.getAfterSaleNo()).append("\n");
            sb.append("类型: ").append(afterSale.getTypeDesc()).append("\n");
            sb.append("状态: ").append(afterSale.getStatusDesc()).append("\n");
            sb.append("退款金额: ¥").append(afterSale.getRefundAmount()).append("\n");

            if (Boolean.TRUE.equals(afterSale.getNeedManualReview())) {
                sb.append("\n注意：该申请需要人工审核，请耐心等待客服处理。");
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("Apply refund failed: orderItemId={}", orderItemId, e);
            return "申请退款失败: " + e.getMessage();
        }
    }

    /**
     * 申请退货退款（已发货订单）
     */
    @Tool("申请退货退款（适用于已发货订单），参数：orderItemId-订单商品ID，reason-退货原因，description-详细说明")
    public String applyReturnRefund(Long orderItemId, String reason, String description) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            if (reason == null || reason.isEmpty()) {
                return "请填写退货原因";
            }

            AfterSaleResponse afterSale = afterSaleService.applyReturnRefund(userId, orderItemId, reason, description);

            StringBuilder sb = new StringBuilder();
            sb.append("退货退款申请已提交！\n");
            sb.append("售后单号: ").append(afterSale.getAfterSaleNo()).append("\n");
            sb.append("类型: ").append(afterSale.getTypeDesc()).append("\n");
            sb.append("状态: ").append(afterSale.getStatusDesc()).append("\n");
            sb.append("退款金额: ¥").append(afterSale.getRefundAmount()).append("\n");
            sb.append("\n后续步骤:\n");
            sb.append("1. 等待客服审核（1-3个工作日）\n");
            sb.append("2. 审核通过后按地址寄回商品\n");
            sb.append("3. 仓库确认收货后退款");

            return sb.toString();
        } catch (Exception e) {
            log.error("Apply return refund failed: orderItemId={}", orderItemId, e);
            return "申请退货退款失败: " + e.getMessage();
        }
    }

    /**
     * 申请换货
     */
    @Tool("申请换货，参数：orderItemId-订单商品ID，newSkuId-新SKU ID，reason-换货原因")
    public String applyExchange(Long orderItemId, Long newSkuId, String reason) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            if (reason == null || reason.isEmpty()) {
                return "请填写换货原因";
            }

            AfterSaleResponse afterSale = afterSaleService.applyExchange(userId, orderItemId, newSkuId, reason);

            StringBuilder sb = new StringBuilder();
            sb.append("换货申请已提交！\n");
            sb.append("售后单号: ").append(afterSale.getAfterSaleNo()).append("\n");
            sb.append("类型: ").append(afterSale.getTypeDesc()).append("\n");
            sb.append("状态: ").append(afterSale.getStatusDesc()).append("\n");
            sb.append("\n注意：换货申请需要人工审核，审核通过后请按指引寄回商品。");

            return sb.toString();
        } catch (Exception e) {
            log.error("Apply exchange failed: orderItemId={}", orderItemId, e);
            return "申请换货失败: " + e.getMessage();
        }
    }

    /**
     * 查询售后详情
     */
    @Tool("查询售后详情，参数：afterSaleId-售后单ID")
    public String getAfterSaleDetail(Long afterSaleId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            AfterSaleResponse afterSale = afterSaleService.getAfterSaleDetail(afterSaleId);

            StringBuilder sb = new StringBuilder();
            sb.append("售后详情:\n");
            sb.append("售后单号: ").append(afterSale.getAfterSaleNo()).append("\n");
            sb.append("类型: ").append(afterSale.getTypeDesc()).append("\n");
            sb.append("状态: ").append(afterSale.getStatusDesc()).append("\n");
            sb.append("退款金额: ¥").append(afterSale.getRefundAmount()).append("\n");
            sb.append("创建时间: ").append(afterSale.getCreatedAt()).append("\n");

            if (Boolean.TRUE.equals(afterSale.getNeedManualReview())) {
                sb.append("审核状态: 需要人工审核\n");
            }

            return sb.toString();
        } catch (Exception e) {
            log.error("Get after sale detail failed: afterSaleId={}", afterSaleId, e);
            return "查询售后详情失败: " + e.getMessage();
        }
    }

    /**
     * 查询用户售后列表
     */
    @Tool("查询当前用户的所有售后申请")
    public String getUserAfterSales() {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            List<AfterSaleResponse> afterSales = afterSaleService.getUserAfterSales(userId);
            if (afterSales == null || afterSales.isEmpty()) {
                return "您还没有售后申请";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("您的售后申请 (共").append(afterSales.size()).append("个):\n\n");
            for (int i = 0; i < afterSales.size(); i++) {
                AfterSaleResponse item = afterSales.get(i);
                sb.append(i + 1).append(". 单号:").append(item.getAfterSaleNo())
                  .append(" | 类型:").append(item.getTypeDesc())
                  .append(" | 状态:").append(item.getStatusDesc())
                  .append(" | 金额:¥").append(item.getRefundAmount())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Get user after sales failed", e);
            return "查询售后列表失败: " + e.getMessage();
        }
    }

    /**
     * 查询售后状态
     */
    public boolean needManualReview(Long afterSaleId) {
        return afterSaleService.needManualReview(afterSaleId);
    }
}
