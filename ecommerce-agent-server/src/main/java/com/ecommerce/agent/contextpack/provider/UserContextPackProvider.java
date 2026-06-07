package com.ecommerce.agent.contextpack.provider;

import com.ecommerce.agent.common.PageResult;
import com.ecommerce.agent.contextpack.ContextPack;
import com.ecommerce.agent.contextpack.ContextPackProvider;
import com.ecommerce.agent.contextpack.ContextPackRequest;
import com.ecommerce.agent.dto.response.SalesOrderResponse;
import com.ecommerce.agent.entity.User;
import com.ecommerce.agent.service.OrderService;
import com.ecommerce.agent.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 用户信息上下文包提供者
 * 包含用户基本信息和近期订单摘要。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UserContextPackProvider implements ContextPackProvider {

    private final UserService userService;
    private final OrderService orderService;

    @Override
    public String getName() {
        return "user-context";
    }

    @Override
    public int getDefaultPriority() {
        return 2;
    }

    @Override
    public int getDefaultTokenBudget() {
        return 500;
    }

    @Override
    public ContextPack build(ContextPackRequest request) {
        Long userId = request.getUserId();
        if (userId == null) {
            return null;
        }

        StringBuilder sb = new StringBuilder();

        try {
            User user = userService.getById(userId);
            if (user != null) {
                sb.append("用户: ").append(user.getNickname() != null ? user.getNickname() : user.getUsername());
                if (user.getMemberLevel() != null) {
                    sb.append(" | 会员等级: ").append(memberLevelName(user.getMemberLevel()));
                }
                sb.append("\n");
            }
        } catch (Exception e) {
            log.debug("Failed to load user info for userId={}: {}", userId, e.getMessage());
        }

        // 近期订单摘要
        try {
            PageResult<SalesOrderResponse> orders = orderService.getUserOrders(userId, null, 1, 3);
            if (orders != null && orders.getList() != null && !orders.getList().isEmpty()) {
                sb.append("近期订单: ").append(orders.getTotal()).append(" 笔");
                for (SalesOrderResponse order : orders.getList()) {
                    sb.append("\n- ").append(order.getOrderNo())
                            .append(" | ").append(order.getStatusDesc())
                            .append(" | ¥").append(order.getPayableAmount());
                }
            } else {
                sb.append("近期无订单记录");
            }
        } catch (Exception e) {
            log.debug("Failed to load recent orders for userId={}: {}", userId, e.getMessage());
        }

        if (sb.length() == 0) {
            return null;
        }

        return ContextPack.builder()
                .name(getName())
                .priority(getDefaultPriority())
                .tokenBudget(getDefaultTokenBudget())
                .content(sb.toString())
                .compressed(false)
                .metadata(Map.of("userId", userId))
                .build();
    }

    private String memberLevelName(int level) {
        return switch (level) {
            case 1 -> "普通会员";
            case 2 -> "银卡会员";
            case 3 -> "金卡会员";
            case 4 -> "钻石会员";
            default -> "Lv." + level;
        };
    }
}
