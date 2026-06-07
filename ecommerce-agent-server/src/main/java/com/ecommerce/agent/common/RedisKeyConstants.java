package com.ecommerce.agent.common;

/**
 * Redis Key常量类
 */
public class RedisKeyConstants {

    /**
     * Key前缀
     */
    private static final String PREFIX = "ecommerce:";

    /**
     * 租户隔离前缀模板 - tenant:{tenantId}:{shopId}:
     */
    private static final String TENANT_PREFIX = PREFIX + "tenant:%d:%d:";

    // ==================== 认证相关 ====================

    /**
     * Token存储 - auth:token:{token}
     */
    public static final String AUTH_TOKEN = PREFIX + "auth:token:%s";

    /**
     * 用户Token映射 - auth:user:token:{userId}
     */
    public static final String AUTH_USER_TOKEN = PREFIX + "auth:user:token:%s";

    // ==================== 限流相关 ====================

    /**
     * 用户级别限流 - rate:user:{userId}:{api}
     */
    public static final String RATE_LIMIT_USER = PREFIX + "rate:user:%s:%s";

    /**
     * IP级别限流 - rate:ip:{ip}:{api}
     */
    public static final String RATE_LIMIT_IP = PREFIX + "rate:ip:%s:%s";

    // ==================== Agent会话相关 ====================

    /**
     * 会话最近消息 - agent:session:recent:{sessionId}
     */
    public static final String AGENT_SESSION_RECENT = PREFIX + "agent:session:recent:%s";

    /**
     * 会话上下文 - agent:session:context:{sessionId}
     */
    public static final String AGENT_SESSION_CONTEXT = PREFIX + "agent:session:context:%s";

    /**
     * 用户会话列表 - agent:user:sessions:{userId}
     */
    public static final String AGENT_USER_SESSIONS = PREFIX + "agent:user:sessions:%s";

    // ==================== 商品相关 ====================

    /**
     * 商品详情缓存 - product:detail:{productId}
     */
    public static final String PRODUCT_DETAIL = PREFIX + "product:detail:%s";

    /**
     * 商品搜索缓存 - product:search:{hash}
     */
    public static final String PRODUCT_SEARCH = PREFIX + "product:search:%s";

    /**
     * 商品分类缓存 - product:category:{categoryId}
     */
    public static final String PRODUCT_CATEGORY = PREFIX + "product:category:%s";

    /**
     * 热门商品列表 - product:hot:{categoryId}
     */
    public static final String PRODUCT_HOT = PREFIX + "product:hot:%s";

    // ==================== 库存相关 ====================

    /**
     * 库存锁定 - inventory:lock:{skuId}:{orderNo}
     */
    public static final String INVENTORY_LOCK = PREFIX + "inventory:lock:%s:%s";

    /**
     * 库存扣减标记 - inventory:deduct:{skuId}
     */
    public static final String INVENTORY_DEDUCT = PREFIX + "inventory:deduct:%s";

    /**
     * SKU库存 - inventory:stock:{skuId}
     */
    public static final String INVENTORY_STOCK = PREFIX + "inventory:stock:%s";

    // ==================== 订单相关 ====================

    /**
     * 订单提交锁 - order:submit:lock:{userId}:{draftId}
     */
    public static final String ORDER_SUBMIT_LOCK = PREFIX + "order:submit:lock:%s:%s";

    /**
     * 订单详情缓存 - order:detail:{orderNo}
     */
    public static final String ORDER_DETAIL = PREFIX + "order:detail:%s";

    /**
     * 用户订单列表 - order:user:{userId}:{status}
     */
    public static final String ORDER_USER_LIST = PREFIX + "order:user:%s:%s";

    /**
     * 订单支付状态 - order:pay:status:{orderNo}
     */
    public static final String ORDER_PAY_STATUS = PREFIX + "order:pay:status:%s";

    // ==================== 验证码相关 ====================

    /**
     * 手机验证码 - captcha:{phone}
     */
    public static final String CAPTCHA_PHONE = PREFIX + "captcha:%s";

    /**
     * 验证码发送频率限制 - captcha:limit:{phone}
     */
    public static final String CAPTCHA_LIMIT = PREFIX + "captcha:limit:%s";

    // ==================== 分布式锁相关 ====================

    /**
     * 通用分布式锁 - lock:{resource}
     */
    public static final String LOCK = PREFIX + "lock:%s";

    /**
     * 订单创建锁 - lock:order:create:{userId}
     */
    public static final String LOCK_ORDER_CREATE = PREFIX + "lock:order:create:%s";

    /**
     * 库存扣减锁 - lock:inventory:{skuId}
     */
    public static final String LOCK_INVENTORY = PREFIX + "lock:inventory:%s";

    // ==================== 租户隔离 Key 方法 ====================

    /**
     * 生成租户隔离的Redis Key
     * 格式: ecommerce:tenant:{tenantId}:{shopId}:{suffix}
     *
     * @param tenantId 租户ID
     * @param shopId   店铺ID
     * @param suffix   业务后缀
     * @return 完整的租户隔离key
     */
    public static String tenantKey(Long tenantId, Long shopId, String suffix) {
        return String.format(TENANT_PREFIX + "%s", tenantId, shopId, suffix);
    }

    /**
     * 租户级商品详情缓存
     */
    public static String tenantProductDetail(Long tenantId, Long shopId, Long productId) {
        return tenantKey(tenantId, shopId, "product:detail:" + productId);
    }

    /**
     * 租户级订单详情缓存
     */
    public static String tenantOrderDetail(Long tenantId, Long shopId, String orderNo) {
        return tenantKey(tenantId, shopId, "order:detail:" + orderNo);
    }

    /**
     * 租户级用户订单列表缓存
     */
    public static String tenantOrderList(Long tenantId, Long shopId, Long userId, String status) {
        return tenantKey(tenantId, shopId, "order:user:" + userId + ":" + status);
    }

    /**
     * 租户级Agent会话上下文
     */
    public static String tenantSessionContext(Long tenantId, Long shopId, String sessionId) {
        return tenantKey(tenantId, shopId, "agent:session:context:" + sessionId);
    }

    /**
     * 租户级Agent会话最近消息
     */
    public static String tenantSessionRecent(Long tenantId, Long shopId, String sessionId) {
        return tenantKey(tenantId, shopId, "agent:session:recent:" + sessionId);
    }

    /**
     * 租户级库存缓存
     */
    public static String tenantInventoryStock(Long tenantId, Long shopId, Long skuId) {
        return tenantKey(tenantId, shopId, "inventory:stock:" + skuId);
    }

    /**
     * 租户级商品分类缓存
     */
    public static String tenantProductCategory(Long tenantId, Long shopId, Long categoryId) {
        return tenantKey(tenantId, shopId, "product:category:" + categoryId);
    }

    /**
     * 租户级分布式锁
     */
    public static String tenantLock(Long tenantId, Long shopId, String resource) {
        return tenantKey(tenantId, shopId, "lock:" + resource);
    }

    // ==================== 工具方法 ====================

    /**
     * 生成完整的Redis Key
     *
     * @param pattern key模式
     * @param args    参数
     * @return 完整的key
     */
    public static String format(String pattern, Object... args) {
        return String.format(pattern, args);
    }
}
