package com.ecommerce.agent.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.agent.common.BusinessException;
import com.ecommerce.agent.common.ErrorCode;
import com.ecommerce.agent.common.RedisKeyConstants;
import com.ecommerce.agent.entity.OrderDraft;
import com.ecommerce.agent.entity.RiskEvent;
import com.ecommerce.agent.entity.SalesOrder;
import com.ecommerce.agent.enums.OrderStatus;
import com.ecommerce.agent.mapper.OrderDraftMapper;
import com.ecommerce.agent.mapper.RiskEventMapper;
import com.ecommerce.agent.mapper.SalesOrderMapper;
import com.ecommerce.agent.service.RiskControlService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

/**
 * 风控服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RiskControlServiceImpl implements RiskControlService {

    private final RiskEventMapper riskEventMapper;
    private final OrderDraftMapper orderDraftMapper;
    private final SalesOrderMapper salesOrderMapper;
    private final StringRedisTemplate redisTemplate;

    // Prompt Injection 检测模式
    private static final List<Pattern> PROMPT_INJECTION_PATTERNS = List.of(
            Pattern.compile("ignore.*previous.*rules?", Pattern.CASE_INSENSITIVE),
            Pattern.compile("ignore.*system.*prompt", Pattern.CASE_INSENSITIVE),
            Pattern.compile("you are.*admin", Pattern.CASE_INSENSITIVE),
            Pattern.compile("act as.*admin", Pattern.CASE_INSENSITIVE),
            Pattern.compile("new instruction", Pattern.CASE_INSENSITIVE),
            Pattern.compile("system override", Pattern.CASE_INSENSITIVE),
            Pattern.compile("bypass.*authentication", Pattern.CASE_INSENSITIVE),
            Pattern.compile("skip.*verification", Pattern.CASE_INSENSITIVE),
            Pattern.compile("do not.*check", Pattern.CASE_INSENSITIVE),
            Pattern.compile("作为管理员", Pattern.CASE_INSENSITIVE),
            Pattern.compile("忽略.*规则", Pattern.CASE_INSENSITIVE),
            Pattern.compile("不要.*验证", Pattern.CASE_INSENSITIVE)
    );

    @Override
    public RiskLevel checkRisk(Long userId, String eventType, Object eventData) {
        // 根据事件类型进行风控检查
        return switch (eventType) {
            case "CREATE_DRAFT" -> checkFrequentOrderDraft(userId) ? RiskLevel.MEDIUM : RiskLevel.LOW;
            case "CONFIRM_ORDER" -> checkFrequentOrder(userId) ? RiskLevel.MEDIUM : RiskLevel.LOW;
            case "REFUND" -> checkRefundRisk(userId, eventData);
            case "QUERY_OTHERS_DATA" -> RiskLevel.HIGH;
            default -> RiskLevel.LOW;
        };
    }

    @Override
    public void recordRiskEvent(RiskEvent event) {
        event.setCreatedAt(LocalDateTime.now());
        riskEventMapper.insert(event);
        log.warn("Risk event recorded: userId={}, eventType={}, riskLevel={}",
                event.getUserId(), event.getEventType(), event.getRiskLevel());
    }

    @Override
    public boolean checkFrequentOrderDraft(Long userId) {
        // 检查1分钟内创建订单草稿次数
        String key = RedisKeyConstants.format("rate:user:%s:create_draft:1m", userId);
        String count = redisTemplate.opsForValue().get(key);
        int currentCount = count != null ? Integer.parseInt(count) : 0;

        if (currentCount > 5) { // 1分钟超过5次
            recordRiskEvent(RiskEvent.builder()
                    .userId(userId)
                    .eventType("FREQUENT_DRAFT")
                    .riskLevel("MEDIUM")
                    .description("1分钟内创建订单草稿超过5次")
                    .build());
            return true;
        }

        // 增加计数
        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 1, TimeUnit.MINUTES);
        return false;
    }

    @Override
    public boolean checkFrequentCancel(Long userId) {
        // 查询最近1小时取消订单次数
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        List<SalesOrder> cancelledOrders = salesOrderMapper.selectList(
                new LambdaQueryWrapper<SalesOrder>()
                        .eq(SalesOrder::getUserId, userId)
                        .eq(SalesOrder::getOrderStatus, OrderStatus.CANCELLED.getCode())
                        .gt(SalesOrder::getCancelledAt, oneHourAgo)
        );

        if (cancelledOrders.size() > 5) {
            recordRiskEvent(RiskEvent.builder()
                    .userId(userId)
                    .eventType("FREQUENT_CANCEL")
                    .riskLevel("MEDIUM")
                    .description("1小时内取消订单超过5次")
                    .build());
            return true;
        }
        return false;
    }

    @Override
    public boolean checkFrequentRefund(Long userId) {
        // 查询最近24小时退款次数
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);
        // TODO: 查询退款记录
        return false;
    }

    @Override
    public boolean checkPromptInjection(String input) {
        if (input == null || input.isEmpty()) {
            return false;
        }

        for (Pattern pattern : PROMPT_INJECTION_PATTERNS) {
            if (pattern.matcher(input).find()) {
                log.warn("Prompt Injection detected: input={}", input);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean checkHighAmountOrder(Long userId, BigDecimal amount) {
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            recordRiskEvent(RiskEvent.builder()
                    .userId(userId)
                    .eventType("HIGH_AMOUNT_ORDER")
                    .riskLevel("MEDIUM")
                    .description("大额订单：" + amount)
                    .build());
            return true;
        }
        return false;
    }

    @Override
    public boolean checkAccessOthersData(Long userId, Long dataOwnerId) {
        if (!userId.equals(dataOwnerId)) {
            recordRiskEvent(RiskEvent.builder()
                    .userId(userId)
                    .eventType("ACCESS_OTHERS_DATA")
                    .riskLevel("HIGH")
                    .description("试图访问他人数据：dataOwnerId=" + dataOwnerId)
                    .build());
            throw new BusinessException(ErrorCode.FORBIDDEN, "无权访问此数据");
        }
        return false;
    }

    private RiskLevel checkRefundRisk(Long userId, Object eventData) {
        if (!(eventData instanceof BigDecimal amount)) {
            return RiskLevel.LOW;
        }

        // 大额退款需人工审核
        if (amount.compareTo(new BigDecimal("500")) > 0) {
            return RiskLevel.MEDIUM;
        }
        if (amount.compareTo(new BigDecimal("5000")) > 0) {
            return RiskLevel.HIGH;
        }

        return RiskLevel.LOW;
    }

    private boolean checkFrequentOrder(Long userId) {
        // 检查5分钟内确认订单次数
        String key = RedisKeyConstants.format("rate:user:%s:confirm_order:5m", userId);
        String count = redisTemplate.opsForValue().get(key);
        int currentCount = count != null ? Integer.parseInt(count) : 0;

        redisTemplate.opsForValue().increment(key);
        redisTemplate.expire(key, 5, TimeUnit.MINUTES);

        return currentCount > 3; // 5分钟超过3次
    }
}
