package com.ecommerce.agent.agent.tools;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.dto.request.CreateOrderDraftRequest;
import com.ecommerce.agent.dto.request.OrderDraftItemRequest;
import com.ecommerce.agent.dto.response.ConfirmOrderResponse;
import com.ecommerce.agent.dto.response.OrderDraftResponse;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.security.UserContext;
import com.ecommerce.agent.service.OrderDraftService;
import com.ecommerce.agent.service.OrderService;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 订单工具 - 供Agent调用
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTool {

    private final OrderDraftService orderDraftService;
    private final OrderService orderService;

    /**
     * 创建订单草稿
     */
    @Tool("创建订单草稿（用户确认后才能生成正式订单），参数：skuIdList-SKU ID列表，quantities-对应数量列表，addressId-地址ID")
    public String createOrderDraft(List<Long> skuIdList, List<Integer> quantities, Long addressId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录后再创建订单";
            }
            if (skuIdList == null || skuIdList.isEmpty()) {
                return "请选择商品";
            }
            if (skuIdList.size() != quantities.size()) {
                return "商品和数量不匹配";
            }

            // 构建请求
            List<OrderDraftItemRequest> items = new ArrayList<>();
            for (int i = 0; i < skuIdList.size(); i++) {
                OrderDraftItemRequest item = new OrderDraftItemRequest();
                item.setSkuId(skuIdList.get(i));
                item.setQuantity(quantities.get(i));
                items.add(item);
            }

            CreateOrderDraftRequest request = new CreateOrderDraftRequest();
            request.setItems(items);
            request.setAddressId(addressId);

            OrderDraftResponse draft = orderDraftService.createOrderDraft(userId, request);

            StringBuilder sb = new StringBuilder();
            sb.append("已为您创建订单草稿:\n");
            sb.append("草稿编号: ").append(draft.getDraftNo()).append("\n");
            sb.append("商品:\n");
            if (draft.getItems() != null) {
                draft.getItems().forEach(item -> {
                    sb.append("- ").append(item.getProductName())
                      .append(" x").append(item.getQuantity())
                      .append(" = ¥").append(item.getTotalPrice())
                      .append("\n");
                });
            }
            sb.append("\n商品总额: ¥").append(draft.getTotalAmount()).append("\n");
            sb.append("运费: ¥").append(draft.getShippingFee()).append("\n");
            sb.append("应付总额: ¥").append(draft.getPayableAmount()).append("\n");
            sb.append("\n请在15分钟内确认订单，系统将自动锁定库存。");
            sb.append("\n如需确认下单，请说\"确认订单\"或点击确认按钮。");

            return sb.toString();
        } catch (Exception e) {
            log.error("Create order draft failed", e);
            return "创建订单草稿失败: " + e.getMessage();
        }
    }

    /**
     * 确认订单草稿（生成正式订单）
     */
    @Tool("确认订单草稿并生成正式订单（需要用户明确同意），参数：draftId-草稿ID")
    public String confirmOrderDraft(Long draftId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            ConfirmOrderResponse confirmResponse = orderService.confirmOrderDraft(userId, draftId);

            // 查询订单详情获取完整信息
            SalesOrderResponse order = orderService.getOrderDetail(userId, confirmResponse.getOrderId());

            StringBuilder sb = new StringBuilder();
            sb.append("订单已生成成功！\n");
            sb.append("订单编号: ").append(confirmResponse.getOrderNo()).append("\n");
            sb.append("支付单号: ").append(confirmResponse.getPaymentNo()).append("\n");
            sb.append("应付金额: ¥").append(confirmResponse.getPayableAmount()).append("\n");
            sb.append("\n支付链接: ").append(confirmResponse.getPaymentUrl()).append("\n");
            sb.append("\n订单将在15分钟内保留，请及时支付。");

            return sb.toString();
        } catch (Exception e) {
            log.error("Confirm order draft failed: draftId={}", draftId, e);
            return "确认订单失败: " + e.getMessage();
        }
    }

    /**
     * 获取订单详情
     */
    @Tool("查询订单详情，参数：orderId-订单ID")
    public String getOrderDetail(Long orderId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            SalesOrderResponse order = orderService.getOrderDetail(userId, orderId);
            if (order == null) {
                return "订单不存在";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("订单详情:\n");
            sb.append("订单编号: ").append(order.getOrderNo()).append("\n");
            sb.append("订单状态: ").append(order.getStatusDesc()).append("\n");
            sb.append("支付状态: ").append(order.getPaymentStatusDesc()).append("\n");
            sb.append("\n商品列表:\n");
            if (order.getItems() != null) {
                order.getItems().forEach(item -> {
                    sb.append("- ").append(item.getProductName())
                      .append(" (").append(item.getSkuName()).append(")")
                      .append(" x").append(item.getQuantity())
                      .append(" = ¥").append(item.getTotalPrice())
                      .append("\n");
                });
            }
            sb.append("\n商品总额: ¥").append(order.getTotalAmount()).append("\n");
            sb.append("优惠金额: ¥").append(order.getDiscountAmount()).append("\n");
            sb.append("运费: ¥").append(order.getShippingFee()).append("\n");
            sb.append("应付总额: ¥").append(order.getPayableAmount()).append("\n");

            return sb.toString();
        } catch (Exception e) {
            log.error("Get order detail failed: orderId={}", orderId, e);
            return "查询订单失败: " + e.getMessage();
        }
    }

    /**
     * 查询用户订单列表
     */
    @Tool("查询当前用户的订单列表，参数：page-页码(默认1)，size-每页数量(默认10)")
    public String getUserOrders(Integer page, Integer size) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }
            if (page == null) page = 1;
            if (size == null) size = 10;

            PageResult<SalesOrderResponse> result = orderService.getUserOrders(userId, null, page, size);
            if (result == null || result.getRecords() == null || result.getRecords().isEmpty()) {
                return "您还没有订单";
            }

            StringBuilder sb = new StringBuilder();
            sb.append("您的订单 (共").append(result.getTotal()).append("个):\n\n");
            for (int i = 0; i < result.getRecords().size(); i++) {
                SalesOrderResponse order = result.getRecords().get(i);
                sb.append(i + 1).append(". 订单号:").append(order.getOrderNo())
                  .append(" | 金额:¥").append(order.getPayableAmount())
                  .append(" | 状态:").append(order.getStatusDesc())
                  .append(" | 支付:").append(order.getPaymentStatusDesc())
                  .append("\n");
            }
            return sb.toString();
        } catch (Exception e) {
            log.error("Get user orders failed", e);
            return "查询订单列表失败: " + e.getMessage();
        }
    }

    /**
     * 取消订单
     */
    @Tool("取消订单，参数：orderId-订单ID")
    public String cancelOrder(Long orderId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            orderService.cancelOrder(userId, orderId);
            return "订单已取消成功";
        } catch (Exception e) {
            log.error("Cancel order failed: orderId={}", orderId, e);
            return "取消订单失败: " + e.getMessage();
        }
    }

    /**
     * 取消订单草稿
     */
    @Tool("取消订单草稿，参数：draftId-草稿ID")
    public String cancelOrderDraft(Long draftId) {
        try {
            Long userId = UserContext.getCurrentUserId();
            if (userId == null) {
                return "请先登录";
            }

            orderDraftService.cancelOrderDraft(userId, draftId);
            return "订单草稿已取消";
        } catch (Exception e) {
            log.error("Cancel order draft failed: draftId={}", draftId, e);
            return "取消草稿失败: " + e.getMessage();
        }
    }
}
