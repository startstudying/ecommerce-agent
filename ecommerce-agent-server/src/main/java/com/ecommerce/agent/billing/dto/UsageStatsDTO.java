package com.ecommerce.agent.billing.dto;

import lombok.Data;

/**
 * 用量统计 DTO
 */
@Data
public class UsageStatsDTO {

    // Agent 对话
    private int agentChatsUsed;
    private int agentChatsLimit;
    private int agentChatsRemaining;
    private double agentChatsPercent;

    // Token
    private long tokensUsed;
    private long tokensLimit;
    private long tokensRemaining;
    private double tokensPercent;

    // 店铺
    private int shopsUsed;
    private int shopsLimit;

    // 员工
    private int staffUsed;
    private int staffLimit;

    // 商品
    private int productsUsed;
    private int productsLimit;

    // 存储
    private int storageUsedGb;
    private int storageLimitGb;
}
